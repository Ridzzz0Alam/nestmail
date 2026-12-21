---
name: build-check
description: Build, test and lint the app, then fix what fails
---
Run, in this order (use gradlew.bat on Windows):

1. `./gradlew assembleDebug`
2. `./gradlew testDebugUnitTest`
3. `./gradlew lintDebug`

For each failure, find the cause and fix it in the code. Don't silence lint rules or skip tests
unless there is a clear reason, and say what it is. If a dependency version can't be resolved, look
up the current version (Context7 if available) and update gradle/libs.versions.toml. Re-run until
everything passes, then report what was wrong and what you changed.
