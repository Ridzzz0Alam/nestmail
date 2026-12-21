# Session Handoff

> Update this file before ending a long or multi-session task. Start the next session by reading this file instead of replaying a long conversation history.

_Last updated: 2026-12-21_

## Goal and Constraints

- **Goal:** NestMail, a personal Android mail client (Kotlin + Jetpack Compose) that talks directly to Zoho over IMAP/SMTP with TLS. The plan is in `docs/ROADMAP.md`, and the project rules are in `CLAUDE.md`.
- **Repo:** `git@github.com:Ridzzz0Alam/nestmail.git`, branch `main`.
- **Commit rule (strict):** `Ridzzz0Alam` is the only author and committer. **No `Co-Authored-By` line for Claude or any AI, with any email**, and no "Generated with" lines. GitHub shows co-author names on the commit, and the owner doesn't want Claude to appear anywhere. `.claude/settings.json` sets `attribution` to empty, so keep it that way.

## State

- The owner added the Android starter project (step 1 of the roadmap) on top of the docs scaffold.
- **Building now works on this machine.** Use Android Studio's JDK (the system JDK 27 isn't supported):
  `JAVA_HOME=/opt/android-studio/jbr ./gradlew assembleDebug testDebugUnitTest lintDebug`
  Result: the build succeeds, 4/4 unit tests pass, and lint reports 0 errors and 9 warnings.
- **Fix made:** `app/build.gradle.kts` now has `compileSdk { version = release(37) { minorApiLevel = 2 } }`, up from 36, because Compose 1.13, Lifecycle 2.11 and Core 1.19 need API 37.1+. minSdk 26 and targetSdk 36 are unchanged.
- `local.properties` (sdk.dir=/home/ridz/Android/Sdk) was created. Git ignores it.
- The roadmap item "First successful build" can be ticked once the owner confirms it in Android Studio. Signing in on the OnePlus 7 is still to do.

## Unresolved Issues (found in review, not yet fixed; the owner hasn't approved them yet)

Setup:
1. `CLAUDE.md` no longer contains `@AGENTS.md`, so the commit-attribution rule in `AGENTS.md` isn't loaded. Add the import or move the rule into `CLAUDE.md`.
2. The README describes a `.claude/settings.json` with permissions (Gradle allowed, asks before commit/push/install, can't read keystores), but the real file only contains `attribution`. Either the permissions file is missing or the README is wrong.
3. `/build-check` and `/next-step` are defined twice, in `.claude/commands/` and `.claude/skills/` (identical). Keep one copy.
4. `.idea/` is ignored by the new `.gitignore` but still tracked from the first commit, and it holds the old Java/JDK 27 module config. Run `git rm --cached -r .idea`.
5. `AGENTS.md`, `docs/architecture.md` and this file were generic placeholders, while `CLAUDE.md` holds the real project info. Fill them in or slim them down.

Code:
6. `AndroidManifest.xml`: add `android:dataExtractionRules`. On Android 12+, `allowBackup="false"` doesn't stop device-to-device transfer (lint: DataExtractionRules).
7. `MessageScreen.kt` `SafeHtml`: the `update` block calls `loadDataWithBaseURL` on every recomposition. Only reload when the HTML changes.
8. `AppViewModel.init` reads SharedPreferences and decrypts with the Keystore on the main thread. Move that to `Dispatchers.IO`, as `CLAUDE.md` requires.

Lint warnings that are only "newer version available": Gradle 9.9.4, Kotlin 2.5.0, activity-compose 1.13.1. There's also a UseKtx style warning for `prefs.edit()`.

## Next Step

1. Ask the owner whether to fix items 1–8, then fix them and run the build, tests and lint.
2. Commit with no AI credit, and push only when the owner asks.
3. Continue with the roadmap using `/next-step` (step 1 still needs testing on a phone, then step 2).
