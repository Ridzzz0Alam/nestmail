package tech.binarynest.nestmail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import tech.binarynest.nestmail.ui.AppViewModel
import tech.binarynest.nestmail.ui.Screen
import tech.binarynest.nestmail.ui.screens.InboxScreen
import tech.binarynest.nestmail.ui.screens.MessageScreen
import tech.binarynest.nestmail.ui.screens.SetupScreen
import tech.binarynest.nestmail.ui.theme.NestMailTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NestMailTheme {
                Surface(Modifier.fillMaxSize()) {
                    NestMailApp()
                }
            }
        }
    }
}

/** Picks the screen to show. Navigation is a plain state value for now; a nav library can come with more screens. */
@Composable
fun NestMailApp(vm: AppViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    when (val screen = state.screen) {
        Screen.Starting -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        Screen.Setup -> SetupScreen(
            form = state.setup,
            onChange = vm::updateSetup,
            onResetServers = vm::resetServers,
            onConnect = vm::connect,
            modifier = Modifier.safeDrawingPadding(),
        )
        Screen.Inbox -> InboxScreen(
            accountEmail = state.account?.email.orEmpty(),
            inbox = state.inbox,
            onRefresh = vm::refreshInbox,
            onOpen = vm::openMessage,
            onSignOut = vm::signOut,
        )
        is Screen.Reading -> MessageScreen(reader = state.reader, onBack = vm::closeMessage)
    }
}
