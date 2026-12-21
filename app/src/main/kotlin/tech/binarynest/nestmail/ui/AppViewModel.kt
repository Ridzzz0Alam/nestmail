package tech.binarynest.nestmail.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tech.binarynest.nestmail.data.AccountStore
import tech.binarynest.nestmail.data.MailAccount
import tech.binarynest.nestmail.data.MessageDetail
import tech.binarynest.nestmail.data.MessageSummary
import tech.binarynest.nestmail.data.ServerSettings
import tech.binarynest.nestmail.data.ZohoRegion
import tech.binarynest.nestmail.data.ZohoServers
import tech.binarynest.nestmail.mail.MailClient
import tech.binarynest.nestmail.mail.cleanAppPassword
import tech.binarynest.nestmail.mail.friendlyMailError
import tech.binarynest.nestmail.security.SecretStore

sealed interface Screen {
    data object Starting : Screen
    data object Setup : Screen
    data object Inbox : Screen
    data class Reading(val uid: Long) : Screen
}

data class SetupForm(
    val email: String = "",
    val displayName: String = "",
    val region: ZohoRegion = ZohoRegion.EU,
    val appPassword: String = "",
    val showAdvanced: Boolean = false,
    /** True once the person typed their own server names; then email/region changes stop overwriting them. */
    val serversEdited: Boolean = false,
    val imapHost: String = "",
    val imapPort: String = "993",
    val smtpHost: String = "",
    val smtpPort: String = "465",
    val busy: Boolean = false,
    val error: String? = null,
)

data class InboxState(
    val messages: List<MessageSummary> = emptyList(),
    val refreshing: Boolean = false,
    val loadedOnce: Boolean = false,
    val error: String? = null,
)

data class ReaderState(
    val detail: MessageDetail? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

data class UiState(
    val screen: Screen = Screen.Starting,
    val account: MailAccount? = null,
    val setup: SetupForm = SetupForm(),
    val inbox: InboxState = InboxState(),
    val reader: ReaderState = ReaderState(),
)

/**
 * Holds what the screens show and does the work behind their buttons.
 * Survives screen rotation; network calls run on Dispatchers.IO.
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val accounts = AccountStore(application)
    private val secrets = SecretStore(application)
    private val mail = MailClient()

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        // Reading SharedPreferences and decrypting with the Keystore is disk/crypto work, so it runs
        // on Dispatchers.IO. Until it finishes the screen stays on Screen.Starting (a spinner).
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                accounts.load()?.takeIf { secrets.get(PASSWORD_KEY) != null }
            }
            if (saved != null) {
                _state.update { it.copy(screen = Screen.Inbox, account = saved) }
                refreshInbox()
            } else {
                _state.update { it.copy(screen = Screen.Setup, setup = withSuggestedServers(SetupForm())) }
            }
        }
    }

    // ---- Setup ----

    fun updateSetup(change: (SetupForm) -> SetupForm) {
        _state.update { s ->
            val before = s.setup
            var after = change(before).copy(error = null)
            val serversTouched = after.imapHost != before.imapHost || after.smtpHost != before.smtpHost ||
                after.imapPort != before.imapPort || after.smtpPort != before.smtpPort
            if (serversTouched) after = after.copy(serversEdited = true)
            if (!after.serversEdited && (after.email != before.email || after.region != before.region)) {
                after = withSuggestedServers(after)
            }
            s.copy(setup = after)
        }
    }

    fun resetServers() {
        _state.update { it.copy(setup = withSuggestedServers(it.setup.copy(serversEdited = false))) }
    }

    fun connect() {
        val form = _state.value.setup
        val email = form.email.trim()
        val password = cleanAppPassword(form.appPassword)
        val imapPort = form.imapPort.toIntOrNull()
        val smtpPort = form.smtpPort.toIntOrNull()
        val problem = when {
            !email.contains('@') -> "Enter your full email address."
            password.isBlank() -> "Enter the app password you made in Zoho."
            form.imapHost.isBlank() || form.smtpHost.isBlank() -> "Server names are missing (see Advanced)."
            imapPort == null || smtpPort == null -> "Ports must be numbers."
            else -> null
        }
        if (problem != null) {
            _state.update { it.copy(setup = it.setup.copy(error = problem)) }
            return
        }

        val account = MailAccount(
            email = email,
            displayName = form.displayName.trim(),
            servers = ServerSettings(form.imapHost.trim(), imapPort!!, form.smtpHost.trim(), smtpPort!!),
        )
        _state.update { it.copy(setup = it.setup.copy(busy = true, error = null)) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    mail.verify(account, password)
                    // Saved only once the sign-in works; still on the IO thread (disk + Keystore).
                    accounts.save(account)
                    secrets.put(PASSWORD_KEY, password)
                }
            }
            result.onSuccess {
                _state.update {
                    it.copy(
                        screen = Screen.Inbox,
                        account = account,
                        // Forget the typed password from memory once it is stored encrypted.
                        setup = it.setup.copy(busy = false, appPassword = ""),
                        inbox = InboxState(),
                    )
                }
                refreshInbox()
            }.onFailure { e ->
                val message = friendlyMailError(e)
                // For `adb logcat`: exception types plus the server's reply. Never the password.
                val types = generateSequence(e) { it.cause }.take(8).joinToString(" <- ") { it.javaClass.simpleName }
                Log.w(TAG, "Sign-in check failed [$types]: $message")
                _state.update { it.copy(setup = it.setup.copy(busy = false, error = message)) }
            }
        }
    }

    // ---- Inbox ----

    fun refreshInbox() {
        val account = _state.value.account ?: return
        if (_state.value.inbox.refreshing) return
        _state.update { it.copy(inbox = it.inbox.copy(refreshing = true, error = null)) }
        viewModelScope.launch {
            val password = withContext(Dispatchers.IO) { secrets.get(PASSWORD_KEY) } ?: return@launch signOut()
            val result = withContext(Dispatchers.IO) { runCatching { mail.fetchInbox(account, password) } }
            _state.update { s ->
                result.fold(
                    onSuccess = { list -> s.copy(inbox = InboxState(messages = list, loadedOnce = true)) },
                    onFailure = { e ->
                        s.copy(inbox = s.inbox.copy(refreshing = false, loadedOnce = true, error = friendlyMailError(e)))
                    },
                )
            }
        }
    }

    // ---- Reading ----

    fun openMessage(uid: Long) {
        val account = _state.value.account ?: return
        _state.update { s ->
            s.copy(
                screen = Screen.Reading(uid),
                reader = ReaderState(loading = true),
                // Show it as read in the list straight away; the server marks it when the body is fetched.
                inbox = s.inbox.copy(messages = s.inbox.messages.map { if (it.uid == uid) it.copy(isRead = true) else it }),
            )
        }
        viewModelScope.launch {
            val password = withContext(Dispatchers.IO) { secrets.get(PASSWORD_KEY) } ?: return@launch signOut()
            val result = withContext(Dispatchers.IO) { runCatching { mail.fetchMessage(account, password, uid) } }
            _state.update { s ->
                if (s.screen != Screen.Reading(uid)) return@update s // the person already went back
                result.fold(
                    onSuccess = { s.copy(reader = ReaderState(detail = it)) },
                    onFailure = { e -> s.copy(reader = ReaderState(error = friendlyMailError(e))) },
                )
            }
        }
    }

    fun closeMessage() {
        _state.update { it.copy(screen = Screen.Inbox, reader = ReaderState()) }
    }

    // ---- Account ----

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            secrets.remove(PASSWORD_KEY)
            accounts.clear()
        }
        _state.update { UiState(screen = Screen.Setup, setup = withSuggestedServers(SetupForm())) }
    }

    private fun withSuggestedServers(form: SetupForm): SetupForm {
        val servers = ZohoServers.serversFor(form.email, form.region)
        return form.copy(
            imapHost = servers.imapHost,
            imapPort = servers.imapPort.toString(),
            smtpHost = servers.smtpHost,
            smtpPort = servers.smtpPort.toString(),
        )
    }

    private companion object {
        const val PASSWORD_KEY = "account_password"
        const val TAG = "NestMail"
    }
}
