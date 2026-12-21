package tech.binarynest.nestmail.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import tech.binarynest.nestmail.data.MessageDetail
import tech.binarynest.nestmail.ui.ReaderState
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(reader: ReaderState, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Message") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                reader.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                reader.error != null -> Text(
                    reader.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                )
                reader.detail != null -> MessageContent(reader.detail)
            }
        }
    }
}

@Composable
private fun MessageContent(detail: MessageDetail) {
    Column(Modifier.fillMaxSize()) {
        SelectionContainer {
            Column(Modifier.padding(16.dp)) {
                Text(detail.subject, style = MaterialTheme.typography.titleLarge)
                Text("From: ${detail.from}", style = MaterialTheme.typography.bodyMedium)
                if (detail.to.isNotBlank()) Text("To: ${detail.to}", style = MaterialTheme.typography.bodySmall)
                detail.receivedAt?.let {
                    Text(
                        it.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        HorizontalDivider()
        when {
            detail.htmlBody != null -> SafeHtml(detail.htmlBody, Modifier.weight(1f).fillMaxWidth())
            detail.textBody != null -> SelectionContainer(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(detail.textBody, modifier = Modifier.padding(16.dp))
            }
            else -> Text("This message has no text to show.", modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * Shows HTML mail without letting it do anything:
 * - no JavaScript,
 * - no network: remote pictures and trackers are not loaded (a "show pictures" button comes later),
 * - no access to the phone's files,
 * - links open in the phone's browser only when tapped.
 */
@Composable
private fun SafeHtml(html: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.blockNetworkLoads = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val uri = request.url
                        if (uri.scheme == "http" || uri.scheme == "https" || uri.scheme == "mailto") {
                            try {
                                view.context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (_: ActivityNotFoundException) {
                                // No app can open it; ignore the tap.
                            }
                        }
                        return true // never navigate inside the mail view
                    }
                }
            }
        },
        update = { webView ->
            // Compose calls update on every recomposition, not only when html changes. Reloading
            // each time would reset scroll and zoom, so remember what was loaded (in the view's tag)
            // and reload only for a different message.
            if (webView.tag != html) {
                webView.tag = html
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
    )
}
