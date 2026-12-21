---
name: next-step
description: Plan and build the next unchecked item from docs/ROADMAP.md
---
Read CLAUDE.md and docs/ROADMAP.md. Find the first unchecked item (or the item named here: $ARGUMENTS).

1. Explain in a few sentences what the item involves and which files will change. If a new library
   is needed, look up its current version and API first (Context7 if available) and say why it is needed.
2. Implement it in small, focused changes that follow the rules in CLAUDE.md (Android 12 / API 31
   compatibility, no secrets in logs, network work on Dispatchers.IO).
3. Add or update unit tests where the logic can be tested on the JVM.
4. Run `./gradlew assembleDebug testDebugUnitTest` (gradlew.bat on Windows) and fix every failure.
5. Tick the item in docs/ROADMAP.md and summarise what changed and how to try it on the phone.
