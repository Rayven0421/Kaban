# AGENTS.md — Rules for coding agents working on Kaban

Kaban is a native Android (Kotlin, Jetpack Compose, Room, Hilt) offline-first personal budget app. The documentation in `docs/` is the **source of truth**. Your job is to implement it task by task, not to redesign it.

## 1. Read before you code

Read in this order (the index with purposes is in `README.md`):

1. `docs/PROJECT_OVERVIEW.md` — what the product is and is not.
2. `docs/IMPLEMENTATION_PLAN.md` — setup, rules, dependency policy, `verifyRules` spec.
3. `docs/TASKS.md` — find the **current task** (the first task not marked done in `docs/PROGRESS.md`).
4. The documents and sections that the task lists under **Docs** (`ARCHITECTURE.md`, `DATABASE.md`, `DESIGN_SYSTEM.md`, `NAVIGATION.md`, `FEATURES.md`, `TESTING.md`).

Then **inspect the actual project files** you will touch. Do not assume they match the documents.

## 2. Work one task at a time

* Implement **only the current task**. Do not start the next one.
* Change **only the files listed in the task** (plus string resources it needs). If another file must change, **stop and report** instead of changing it.
* Keep the project compiling after every task. Do not leave half-finished code, commented-out blocks, or TODOs that break the build.
* Phase 10 tasks (journal) and anything about cloud/Firebase are **off limits** unless the owner says otherwise in writing.

## 3. Architecture and design rules (enforced by `./gradlew verifyRules`)

* Layers: `domain` (pure Kotlin) ← `data` ; `feature` uses `domain` + `core`. Never import Room/DataStore into `feature`; never import Android classes into `domain` (except `androidx.paging` types).
* MVVM: one `StateFlow` UI state per ViewModel; stateless `XContent` + stateful `XScreen`; ViewModels depend on repository **interfaces**.
* Money is `Long` minor units. **Never** `Double`/`Float` for money. Dates are `LocalDate`. IDs are UUID strings.
* Time: use the injected `Clock`; never `LocalDate.now()`, `System.currentTimeMillis()`, `Instant.now()` without it.
* Errors: write operations return `AppResult`; **never swallow exceptions**; no empty `catch`; show every failure to the user via `UiText` (no raw exception text).
* UI: all text in `strings.xml`; colours only from the theme (hex literals only in the files allowed by `verifyRules`); spacing/shapes from `KabanSpacing`/`KabanShapes`; reuse components from the catalogue in `docs/DESIGN_SYSTEM.md` §12 — **search it before creating a component**.
* Adaptive UI: read `rememberKabanLayout()`; **never compare raw dp values** in screens.
* Database: never `fallbackToDestructiveMigration`; every schema change = version bump + migration + schema JSON + test + `DATABASE.md` update.
* No `LiveData`, no `GlobalScope`, no network code, no `INTERNET` permission, no Firebase.

## 4. Do not invent

* Do not invent classes, interfaces, APIs, routes, tables, columns, dependencies, or version numbers. Use **only** names in `docs/ARCHITECTURE.md` §5–§8, `docs/DESIGN_SYSTEM.md` §12, `docs/NAVIGATION.md` §2–§4, `docs/DATABASE.md`, or named in the task.
* Do not add or upgrade a dependency unless the task says so. Versions go only in `gradle/libs.versions.toml` and must be real, compatible versions (use Android Studio's suggestions or official release notes). If unsure, **stop and ask**.
* Do not copy code from AshNotes or Xpensify. Both are reference ideas only.

## 5. Scope discipline

* Do not modify unrelated files. Do not rename, move, or reformat files you do not need to change. Do not fix unrelated warnings.
* No unnecessary refactoring. Do not "improve" working code outside the task.
* Do not duplicate existing implementations: before writing a helper, search the project for an existing one (formatters, components, validators, calculators).
* Keep files under ~300 lines; split by responsibility.
* Protected files change **only** in a task that names them: `gradle/libs.versions.toml`, Gradle build files, `AndroidManifest.xml`, entities/DAOs/migrations/schema JSON, theme token files, everything in `docs/` except `docs/PROGRESS.md` and `docs/DECISIONS.md`.

## 6. Tests and verification

* Write the tests the task lists (unit, ViewModel, Room, Compose UI). Tests must call production code (no tautological tests). Use hand-written fakes from `test/fakes/`.
* Before marking a task done run its **Verify** commands. Standard: `./gradlew verifyRules test lint assembleDebug` (**V0**). Instrumented tests (**V1**) need a running emulator: `./gradlew connectedDebugAndroidTest`. On Windows use `gradlew.bat`.
* Instrumented tests must actually be **run**; never claim they pass without running them.
* If a test fails, fix the code (or the test if it is wrong, explaining why). Never delete, skip, or weaken a test or a `verifyRules` rule to get green.

## 7. Documentation upkeep

* Update `docs/PROGRESS.md` after each task (date, task id, commit, commands, results, deviations).
* If you must change an architectural decision, a table, a route, or a class name: **stop**, explain, and wait for the owner's approval; then update every affected document in the same change. Documents and code must never disagree.
* Record owner decisions in `docs/DECISIONS.md`.

## 8. When to stop and ask

Stop and ask the owner (do not guess) when: documents contradict each other; a task needs a file or class that is not documented; a dependency or version conflict appears; a task seems to require changing a protected file not named in it; a requirement is ambiguous; a test cannot pass without changing the specification; the build or emulator is unavailable.

## 9. Report format after each task

1. Task id and title.
2. Files created/modified/deleted (full paths).
3. Commands run and their results (pass/fail, test counts).
4. Deviations from the task or documents, with reasons.
5. Blockers or questions.
6. Confirmation that no unrelated files changed.

## 10. Git

One commit per task: `P4-T05: Transaction editor ViewModel`. Do not commit secrets, keystores, `local.properties`, or build output. Never create or commit a keystore.

## 11. Batch mode (only when the owner's prompt says "batch mode")

In batch mode you may continue to the next task, but only after the current task is
fully done:
1. The task's Verify commands passed (you ran them; paste the result).
2. You fixed failures yourself, at most 3 attempts per failure. After that, stop.
3. You updated docs/PROGRESS.md (date, task id, commands, results).
4. You committed: `Pn-Tnn: title` (if you cannot run git, stop and tell me).
   Then re-read AGENTS.md and the next task in docs/TASKS.md and continue.

Stop immediately (do not continue) when: a blocker or document conflict appears;
a dependency/version conflict appears; a task needs a protected file not named in it;
you have failed the same thing 3 times; a HUMAN/manual step is next (P1-T04 fonts,
manual XLSX/offline checks, signing keys); a phase gate is reached; or you have
completed 5 tasks in this run.
Never leave the build broken when you stop.

## 12. PROGRESS date and time

the progress should be using os time so it will be accurate.