# NestMail

A personal Android mail client that connects straight to your mail provider's servers
(Zoho first), with no other company's cloud in between. Kotlin + Jetpack Compose.
Works on Android 8.0 and newer, including the OnePlus 7 on Android 12.

**What works now (step 1):** add your Zoho account, see your Inbox (pull to refresh), and open
messages (HTML mail shown safely: no scripts, no remote pictures). The plan for the rest is in
[docs/ROADMAP.md](docs/ROADMAP.md).

## 1. Prepare your Zoho account (once)

1. **Turn on IMAP:** Zoho Mail › Settings › Mail Accounts › your address › tick **IMAP Access** › Save.
   If you don't see the option, your Zoho admin has turned it off for the organisation.
2. **Make an app password:** in Zoho Accounts (accounts.zoho.eu, or .com) › Security ›
   App Passwords › Generate New Password, named "NestMail". Copy it. You'll type it into the app
   on your phone. Never put it in the code or send it to anyone.
3. **Check your region:** look at the address bar when you use Zoho Mail in the browser.
   `mail.zoho.eu` means EU (the app's default), `mail.zoho.com` means United States, etc.

For `ridwan@binarynest.tech` the app fills in `imappro.zoho.<region>` (port 993) and
`smtppro.zoho.<region>` (port 465) for you.

## 2. Build and run in Android Studio

1. Install the latest **Android Studio** (it comes with the JDK and Android SDK it needs).
2. Unzip this folder, then **File › Open** and choose the `NestMail` folder.
3. Let Gradle sync. The first sync downloads Gradle and the libraries, which takes a few minutes.
   If Android Studio offers to install a missing SDK platform or update a version, accept.
4. Run it:
   - **On your OnePlus 7:** Settings › About phone › tap *Build number* 7 times; then
     Settings › System › Developer options › turn on *USB debugging*. Plug in the phone, allow the
     computer, pick it in the device list, and press **Run ▶**.
   - **On an emulator:** Device Manager › create a device (e.g. Pixel, API 31 to match Android 12) › Run ▶.
5. In the app: enter your address, name and the app password, pick your region, tap **Connect**.

From a terminal: `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`), and
`./gradlew testDebugUnitTest` for the tests.

> This project was written without access to Google's Maven servers, so it has not been compiled
> yet. Library versions were checked against current documentation on 2026-12-21. If the first
> sync or build reports an error, open Claude Code in this folder and run `/build-check` (see below),
> or paste the error into a chat.

## 3. Keep building it with Claude Code

The project comes ready for Claude Code:

| File | What it does |
|---|---|
| `CLAUDE.md` | Project guide Claude Code reads every session: goals, your accounts, Android 12 rules, security rules, commands |
| `docs/ROADMAP.md` | The step-by-step plan with checkboxes |
| `.claude/settings.json` | Lets Claude Code run Gradle and read logs without asking each time. It asks before commits, pushes and installs, and can't read signing keys |
| `.claude/commands/next-step.md` | `/next-step`: plans and builds the next roadmap item, runs the build and tests, ticks the box |
| `.claude/commands/build-check.md` | `/build-check`: builds, tests and lints, and fixes what fails |

To use it: install Claude Code (see https://docs.claude.com/en/docs/claude-code), open a terminal in
the `NestMail` folder, run `claude`, then type `/build-check` for the first build, and `/next-step`
whenever you want to move on. Adding the Context7 MCP server lets it look up current library docs too.

Tip: `git init` and commit before each step, so you can always go back.

## Project layout

```
app/src/main/kotlin/tech/binarynest/nestmail/
  MainActivity.kt           entry point, picks the screen
  data/                     account model, Zoho servers, account storage
  mail/                     IMAP/SMTP client (Angus Mail), readable error messages
  security/SecretStore.kt   app password encrypted with an Android Keystore key
  ui/                       ViewModel, screens (Setup, Inbox, Message), theme
```

NestMail is your own project. It is not affiliated with Zoho, Microsoft or MailCraft.
