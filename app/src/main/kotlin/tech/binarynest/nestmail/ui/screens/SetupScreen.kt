package tech.binarynest.nestmail.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import tech.binarynest.nestmail.data.ZohoRegion
import tech.binarynest.nestmail.ui.SetupForm

@Composable
fun SetupScreen(
    form: SetupForm,
    onChange: ((SetupForm) -> SetupForm) -> Unit,
    onResetServers: () -> Unit,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Add your Zoho account", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Before you start, in Zoho:", style = MaterialTheme.typography.titleSmall)
                Text("1. Zoho Mail › Settings › Mail Accounts › tick IMAP Access, then Save.")
                Text("2. accounts.zoho.eu (or .com) › Security › App Passwords › Generate. Use that password below, not your normal one.")
            }
        }

        OutlinedTextField(
            value = form.email,
            onValueChange = { v -> onChange { it.copy(email = v) } },
            label = { Text("Email address") },
            placeholder = { Text("you@company.com") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.displayName,
            onValueChange = { v -> onChange { it.copy(displayName = v) } },
            label = { Text("Your name (shown on mail you send)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.appPassword,
            onValueChange = { v -> onChange { it.copy(appPassword = v) } },
            label = { Text("Zoho app password") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) { Text(if (showPassword) "Hide" else "Show") }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Where do you sign in to Zoho Mail?", style = MaterialTheme.typography.titleSmall)
        Column {
            ZohoRegion.entries.forEach { region ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = form.region == region,
                            onClick = { onChange { it.copy(region = region) } },
                            role = Role.RadioButton,
                        )
                        .padding(vertical = 2.dp),
                ) {
                    RadioButton(selected = form.region == region, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Text(region.label)
                }
            }
        }

        TextButton(onClick = { onChange { it.copy(showAdvanced = !it.showAdvanced) } }) {
            Text(if (form.showAdvanced) "Hide server settings" else "Advanced: server settings")
        }
        if (form.showAdvanced) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.imapHost,
                    onValueChange = { v -> onChange { it.copy(imapHost = v) } },
                    label = { Text("IMAP server") },
                    singleLine = true,
                    modifier = Modifier.weight(3f),
                )
                OutlinedTextField(
                    value = form.imapPort,
                    onValueChange = { v -> onChange { it.copy(imapPort = v.filter(Char::isDigit)) } },
                    label = { Text("Port") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.smtpHost,
                    onValueChange = { v -> onChange { it.copy(smtpHost = v) } },
                    label = { Text("SMTP server") },
                    singleLine = true,
                    modifier = Modifier.weight(3f),
                )
                OutlinedTextField(
                    value = form.smtpPort,
                    onValueChange = { v -> onChange { it.copy(smtpPort = v.filter(Char::isDigit)) } },
                    label = { Text("Port") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                "Both use TLS (IMAP 993, SMTP 465). Unencrypted connections are not allowed.",
                style = MaterialTheme.typography.bodySmall,
            )
            if (form.serversEdited) {
                TextButton(onClick = onResetServers) { Text("Use Zoho's settings again") }
            }
        }

        form.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = onConnect, enabled = !form.busy, modifier = Modifier.fillMaxWidth()) {
            if (form.busy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Checking with Zoho…")
            } else {
                Text("Connect")
            }
        }
    }
}
