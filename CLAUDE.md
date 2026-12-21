# NestMail: project guide for Claude Code

A personal Android mail client, written in Kotlin with Jetpack Compose. It connects **directly**
to each account's own mail servers (IMAP/SMTP over TLS), with no other company's cloud in the
middle. It exists because reading Zoho mail through Outlook delayed work mail during Microsoft
outages. It is also a learning project: explain non-obvious code and decisions briefly when making
changes, in plain words.

## Owner and accounts
- Work: `ridwan@binarynest.tech`, Zoho Mail with a company domain → servers `imappro.zoho.<region>` /
  `smtppro.zoho.<region>`, IMAP 993 / SMTP 465, both TLS. Region is most likely EU (`zoho.eu`).
  Sign-in uses a Zoho **app password**.
- Personal: added in roadmap step 5 (provider still to be decided).
- University (Microsoft 365): **out of scope**. Never add workarounds for an organisation's sign-in
  policy (borrowed client IDs, scraping web sessions, etc.).

## Devices
- Must work on a **OnePlus 7 running Android 12 (API 31)**. `minSdk = 26`, `targetSdk = 36`.
- Before using any API above level 26, check its level and guard it with `Build.VERSION.SDK_INT`.
- Android 12 needs no notification permission (that starts at Android 13 / API 33): ask for
  `POST_NOTIFICATIONS` only on 33+.
- OnePlus (OxygenOS) stops background apps aggressively. Step 4 must explain the battery-optimisation
  setting to the user and must not rely on long-running background work without a foreground service.

## Stack (versions in `gradle/libs.versions.toml`)
- AGP 9.x with **built-in Kotlin**: do NOT add the `org.jetbrains.kotlin.android` plugin. The Kotlin
  version in the catalog drives both KGP (root `buildscript`) and the Compose compiler plugin; keep them equal.
- Jetpack Compose + Material 3 (Compose BOM). No icon library yet: use text buttons or add
  `material-icons-core` deliberately.
- Mail: Angus Mail (`org.eclipse.angus:angus-mail`, Jakarta Mail API, `jakarta.mail.*` imports).
- Before adding or upgrading a library, check its current version and API in the docs (Context7
  MCP if available) rather than relying on memory.

## Layout
```
app/src/main/kotlin/tech/binarynest/nestmail/
  MainActivity.kt          app entry + which screen to show
  data/                    models, Zoho server settings, account storage (no secrets)
  mail/                    MailClient (IMAP/SMTP, blocking: call on Dispatchers.IO), error messages
  security/SecretStore.kt  app password encrypted with an Android Keystore AES-GCM key
  ui/AppViewModel.kt       screen state and actions
  ui/screens/              Setup, Inbox, Message
  ui/theme/                Material 3 theme (dynamic colour on Android 12+)
app/src/test/              JVM unit tests
docs/ROADMAP.md            the step-by-step plan with checkboxes
```

## Commands
On Windows use `gradlew.bat` instead of `./gradlew`.
- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- Lint: `./gradlew lintDebug`
- Install on a connected phone: `./gradlew installDebug`
- Read the app's log: `adb logcat --pid=$(adb shell pidof tech.binarynest.nestmail)`

After any code change, run the build and the unit tests and fix what fails before saying it's done.

## Rules
- **Security**
  - Never log, print, toast or put into exceptions a password, app password or token.
  - Secrets go only through `SecretStore`.
  - TLS only: never allow plain-text connections (the network security config forbids them) and
    never turn off certificate checks.
- **Privacy**
  - HTML mail stays sandboxed: no JavaScript, no network loads unless the user asks for pictures,
    no file access.
  - Opening the list must not mark mail as read.
- **No middlemen:** the app talks only to the account's own servers. No analytics, crash-reporting
  SDKs or Google Play Services / Firebase without the owner asking.
- **Threads:** network and disk work runs off the main thread (`Dispatchers.IO`).
- **Scope:** keep changes small and focused on the roadmap step being worked on. Update
  `docs/ROADMAP.md` checkboxes when a step's items are done.
- **Credentials:** don't commit `local.properties`, keystores or any credentials.
- **Commits:** the owner, `Ridzzz0Alam` (from the git config), is the only author and committer.
  Never pass `--author`, set `GIT_AUTHOR_*` / `GIT_COMMITTER_*` or change `user.name` / `user.email`.
  No AI credit of any kind: no `Co-Authored-By:` line for Claude or any other AI (whatever the
  email) and no "Generated with …" lines, in commits or PR bodies. Keep `attribution` empty in
  `.claude/settings.json`. Commit and push only when the owner asks.
- **Long tasks:** before ending an unfinished session, update `docs/handoff.md`; start the next
  session by reading it.
