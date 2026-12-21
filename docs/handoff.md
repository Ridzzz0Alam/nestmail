# Session Handoff

> Update this file before ending a long or multi-session task. Start the next session by reading this file instead of replaying a long conversation history.

_Last updated: 2026-12-21_

## Goal and Constraints

- **Goal:** NestMail, a personal Android mail client (Kotlin + Jetpack Compose) that talks directly to Zoho over IMAP/SMTP with TLS. The plan is in `docs/ROADMAP.md`, the rules are in `CLAUDE.md`, and the design is in `docs/architecture.md`.
- **Repo:** `git@github.com:Ridzzz0Alam/nestmail.git`, branch `main`.
- **Commit rule (strict, also in `CLAUDE.md`):** `Ridzzz0Alam` is the only author and committer. No `Co-Authored-By` line or "Generated with" line for any AI.

## State

- **Build:** `JAVA_HOME=/opt/android-studio/jbr ./gradlew assembleDebug testDebugUnitTest lintDebug` (the system JDK 27 isn't supported). The build succeeds, 4/4 tests pass, and lint shows 0 errors and 8 warnings: 4 UseKtx for `prefs.edit()`, and the rest are "newer version available" or "old targetSdk".
- **Phone:** the OnePlus 7 (GM1900, Android 12) is paired over wireless debugging and shows up as `adb-a6f5ca55-…._adb-tls-connect._tcp` (192.168.100.4). adb is at `~/Android/Sdk/platform-tools/adb`. `installDebug` works, and the app launches to the Setup screen with no crash.
- **All 8 review items are fixed:** the commit rule was moved into `CLAUDE.md`, `AGENTS.md` and `architecture.md` were filled in, `.claude/settings.json` now has permissions, the duplicate `.claude/commands/` was removed, `.idea/` is untracked, `dataExtractionRules` and `fullBackupContent` exclude everything, `SafeHtml` reloads only when the HTML changes, and the ViewModel's store and Keystore calls now run on `Dispatchers.IO`.

## Next Step

1. The owner signs in with the Zoho app password on the phone and checks the Inbox and opening a message. Then tick the step 1 boxes in `docs/ROADMAP.md`: "First successful build" (it has built from the CLI; confirm in Android Studio) and "Signed in on the OnePlus 7".
2. Then do step 2 with `/next-step`.
