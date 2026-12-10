# GEMINI.md — Instructions for Gemini in Android Studio

This project is **Kaban**, a native Android offline-first budget app. Follow these steps every time.

1. **Read `AGENTS.md` first** and obey it. It overrides your defaults.
2. **Read the documentation index** in `README.md`, then `docs/IMPLEMENTATION_PLAN.md`.
3. **Follow `docs/TASKS.md` sequentially.** The current task is the first one not recorded as done in `docs/PROGRESS.md`. Never skip ahead.
4. **Inspect the actual project** (open the files the task lists and their neighbours) **before** modifying anything. Do not assume files, classes or dependencies exist.
5. **Implement only the current task.** Change only the files it lists. If you need to change anything else, stop and ask.
6. **Use only documented names.** Class names are in `docs/ARCHITECTURE.md` §5–§8 and `docs/DESIGN_SYSTEM.md` §12; routes in `docs/NAVIGATION.md`; tables in `docs/DATABASE.md`. Do not invent APIs, dependencies, or version numbers.
7. **Keep the build green.** Run the task's **Verify** commands (standard: `./gradlew verifyRules test lint assembleDebug`; instrumented: `./gradlew connectedDebugAndroidTest`). Do not claim a test passed unless you ran it.
8. **Report** at the end: files modified (full paths), build and test results, deviations, blockers.
9. **Cloud rules (Phases 12–13):** Firebase and sign-in code only in `data/cloud/`, `feature/account/`, `di/`; Room stays the source of truth; never commit `google-services.json` or secrets; never draw provider logos (use the owner's official assets). Phase 8B (Archive) comes before P8-T02.
10. **Identify blockers instead of guessing.** If documents conflict, something is undocumented, a version conflict appears, or a requirement is ambiguous: stop and ask the owner.

Small context? Work from the task text plus the sections it cites; do not try to read every document at once. Start a fresh chat per task.
