package tech.binarynest.nestmail.data

import android.content.Context

/**
 * Saves the account's non-secret settings (address, name, servers) in the app's private storage.
 * One account for now; step 5 of docs/ROADMAP.md turns this into a list.
 */
class AccountStore(context: Context) {

    private val prefs = context.getSharedPreferences("account", Context.MODE_PRIVATE)

    fun load(): MailAccount? {
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val imapHost = prefs.getString(KEY_IMAP_HOST, null) ?: return null
        val smtpHost = prefs.getString(KEY_SMTP_HOST, null) ?: return null
        return MailAccount(
            email = email,
            displayName = prefs.getString(KEY_NAME, "").orEmpty(),
            servers = ServerSettings(
                imapHost = imapHost,
                imapPort = prefs.getInt(KEY_IMAP_PORT, 993),
                smtpHost = smtpHost,
                smtpPort = prefs.getInt(KEY_SMTP_PORT, 465),
            ),
        )
    }

    fun save(account: MailAccount) {
        prefs.edit()
            .putString(KEY_EMAIL, account.email)
            .putString(KEY_NAME, account.displayName)
            .putString(KEY_IMAP_HOST, account.servers.imapHost)
            .putInt(KEY_IMAP_PORT, account.servers.imapPort)
            .putString(KEY_SMTP_HOST, account.servers.smtpHost)
            .putInt(KEY_SMTP_PORT, account.servers.smtpPort)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "display_name"
        const val KEY_IMAP_HOST = "imap_host"
        const val KEY_IMAP_PORT = "imap_port"
        const val KEY_SMTP_HOST = "smtp_host"
        const val KEY_SMTP_PORT = "smtp_port"
    }
}
