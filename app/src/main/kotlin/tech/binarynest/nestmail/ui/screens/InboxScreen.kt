package tech.binarynest.nestmail.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tech.binarynest.nestmail.data.MessageSummary
import tech.binarynest.nestmail.ui.InboxState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    accountEmail: String,
    inbox: InboxState,
    onRefresh: () -> Unit,
    onOpen: (Long) -> Unit,
    onSignOut: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Inbox")
                        Text(accountEmail, style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    // A button as well as pull-to-refresh, for accessibility.
                    TextButton(onClick = onRefresh, enabled = !inbox.refreshing) { Text("Refresh") }
                    TextButton(onClick = onSignOut) { Text("Sign out") }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = inbox.refreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                inbox.error?.let { error ->
                    item {
                        Text(
                            error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                if (inbox.loadedOnce && inbox.messages.isEmpty() && inbox.error == null) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("Your Inbox is empty.")
                        }
                    }
                }
                items(inbox.messages, key = { it.uid }) { message ->
                    MessageRow(message, onClick = { onOpen(message.uid) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun MessageRow(message: MessageSummary, onClick: () -> Unit) {
    val weight = if (message.isRead) FontWeight.Normal else FontWeight.Bold
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                message.from,
                fontWeight = weight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(shortDate(message.receivedAt), style = MaterialTheme.typography.bodySmall)
        }
        Text(
            message.subject,
            fontWeight = weight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Today: the time. Earlier: the date. */
private fun shortDate(instant: Instant?): String {
    if (instant == null) return ""
    val zone = ZoneId.systemDefault()
    val time = instant.atZone(zone)
    return if (time.toLocalDate() == LocalDate.now(zone)) {
        time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    } else {
        time.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT))
    }
}
