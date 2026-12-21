# Architecture

How NestMail fits together. Rules and commands are in [`CLAUDE.md`](../CLAUDE.md); the plan is in
[`ROADMAP.md`](ROADMAP.md).

## Overview

A single-activity Android app (Kotlin, Jetpack Compose, Material 3). It has no backend: the phone
connects straight to the mail account's own servers, IMAP on 993 and SMTP on 465, both over TLS.
It uses Angus Mail (Jakarta Mail).

```
MainActivity ──► AppViewModel (StateFlow<UiState>) ──► Screens (Setup / Inbox / Message)
                      │
                      ├── AccountStore   SharedPreferences "account": address, name, servers
                      ├── SecretStore    SharedPreferences "secrets": app password, AES-GCM
                      │                  encrypted with an Android Keystore key
                      └── MailClient     blocking IMAP/SMTP calls, run on Dispatchers.IO
```

## Modules (`app/src/main/kotlin/tech/binarynest/nestmail/`)

| Package | Responsibility |
|---|---|
| `MainActivity.kt` | Entry point; picks the screen from `UiState.screen` |
| `data/` | Models (`MailAccount`, `MessageSummary`, `MessageDetail`), Zoho server defaults, `AccountStore` |
| `mail/` | `MailClient` (verify sign-in, fetch Inbox, fetch one message), readable error messages |
| `security/` | `SecretStore`: the only place secrets are stored |
| `ui/` | `AppViewModel`, Compose screens, theme |

## Data flow

1. **Start:** `AppViewModel` loads the saved account and checks for the password on `Dispatchers.IO`.
   The screen stays on `Starting` until that finishes, then shows `Inbox` or `Setup`.
2. **Setup:** it checks the sign-in against both IMAP and SMTP. Only after that works does it save
   the account and encrypt the password.
3. **Inbox:** it opens the folder read-only and fetches the newest 50 headers, so mail isn't marked as read.
4. **Message:** it fetches the body, which marks that message as read on the server. HTML is shown in
   a locked-down WebView with no JS, no network, no file access, and links that open outside the app.

## Invariants

- TLS only (`network_security_config.xml` forbids cleartext); certificate checks are never turned off.
- Secrets are never logged and are never backed up or transferred (`allowBackup="false"` plus
  `data_extraction_rules.xml`). The Keystore key never leaves the phone anyway.
- Network and disk work runs off the main thread.
- No third-party services: no analytics, crash reporting, or Play Services.
