# Kaban

**Know what’s left.** Kaban is a native Android, offline-first personal budget manager: it tracks income, expenses and savings, compares spending with budgets, follows savings goals, and exports reports — with no account and no internet.

> **Status: documentation complete, implementation not started.** This repository starts as a documentation package. Gemini (or any coding agent) implements the app task by task from `docs/TASKS.md`.

Kaban is a **completely new project** that combines ideas from two existing projects — AshNotes (native Android architecture, design tokens, Budget Meter) and Xpensify (dashboard, navigation and responsive UI concepts). No source code is merged.

---

## Technology stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 with a custom design system (no dynamic colour) |
| Architecture | MVVM, Clean Architecture layers (domain / data / presentation), single Gradle module |
| Persistence | Room (exported schemas, no destructive migrations), DataStore Preferences |
| DI / async | Hilt, Kotlin Coroutines and Flow |
| Navigation | Navigation Compose (type-safe routes), adaptive floating bar / rail / sidebar |
| Lists | Paging 3 (History only) |
| Charts, exports | Custom Compose Canvas charts; PDF via `PdfDocument`; hand-built `.xlsx`; CSV |
| Min SDK | 26 |
| Cloud (Phases 12–13) | Optional: Firebase Auth (Google through Credential Manager, email; Facebook optional) and Cloud Firestore, **Room-first sync**; the app is fully usable without an account |

Full details: `docs/ARCHITECTURE.md`, `docs/IMPLEMENTATION_PLAN.md`.

---

## Setup

1. Install the **current stable Android Studio** (bundled JDK, Android SDK). Create a phone emulator and a tablet emulator (and enable the resizable emulator if available).
2. Create a new Android Studio project: **Empty Activity (Jetpack Compose)**, name **Kaban**, package **`com.kaban.app`**, Kotlin DSL, minimum SDK **API 26**.
3. Copy this package into the project root: `README.md`, `AGENTS.md`, `GEMINI.md` in the root and the ten files in `docs/`.
4. `git init`, add a `.gitignore` (Android Studio default plus `local.properties`, `*.jks`, `*.keystore`), commit.
5. Download the fonts **Bricolage Grotesque** (Medium, SemiBold, Bold) and **Instrument Sans** (Regular, Medium, SemiBold) as static `.ttf` files (SIL Open Font License, from Google Fonts) and keep them ready for task P1-T04 (file names in `docs/DESIGN_SYSTEM.md` §4).
6. Confirm the untouched template syncs and builds, and note the Kotlin/AGP/Gradle versions.
   - **Before Phase 12 (accounts and cloud sync):** use your existing Firebase project and follow `docs/IMPLEMENTATION_PLAN.md` §2.6 — add the Android app (`com.kaban.app`) with SHA-1/SHA-256, enable Email/Password and Google sign-in, create Firestore with the rules in `firebase/firestore.rules` (created in P12-T01; text in `docs/DATABASE.md` §15.3), download `google-services.json` into `app/` (it is git-ignored), and add the official Google logo asset. The project still builds without that file.
7. Open Gemini in Android Studio and give it the prompt: *“Read AGENTS.md and GEMINI.md, then perform the current task from docs/TASKS.md.”* Start a **new chat for each task**.

A fresh clone must build **without** any secret file. Release signing is optional and read from `local.properties` (`kaban.keystore.path`, `kaban.keystore.password`, `kaban.key.alias`, `kaban.key.password`); never commit these.

## Build and verify

| Purpose | Command (Windows: `gradlew.bat`) |
|---|---|
| Architecture rules | `./gradlew verifyRules` *(available after task P1-T10)* |
| Unit tests | `./gradlew test` |
| Lint | `./gradlew lint` |
| Instrumented tests (emulator running) | `./gradlew connectedDebugAndroidTest` |
| Debug build | `./gradlew assembleDebug` |
| Release build | `./gradlew assembleRelease` |
| Everything quick (**V0**) | `./gradlew verifyRules test lint assembleDebug` |

---

## Documentation index and reading order

Read in this order. The coding agent reads files 1–4 before starting and the cited sections of the rest for each task.

| # | File | Purpose |
|---|---|---|
| 1 | `AGENTS.md` | Rules every coding agent must follow: scope discipline, no invention, verification, reporting |
| 2 | `GEMINI.md` | Short Gemini-specific procedure that points to the rules and tasks |
| 3 | `docs/PROJECT_OVERVIEW.md` | What Kaban is: identity, users, scope, MVP, non-goals, the notes decision, source-project audit, assumptions |
| 4 | `docs/IMPLEMENTATION_PLAN.md` | **Main guide:** setup, dependency policy, `verifyRules` spec, sequence, per-phase expectations, risks |
| 5 | `docs/TASKS.md` | **117 small sequential tasks** (ID, objective, docs, files, requirements, acceptance, verification) |
| 6 | `docs/ARCHITECTURE.md` | Layers, MVVM, data flow diagrams, error handling, DI, **canonical class catalogue** |
| 7 | `docs/DATABASE.md` | Room schema, SQL queries, calculation formulas (`CALC-xx`), integrity rules (`INV-xx`), repository contracts, migrations, backup format |
| 8 | `docs/DESIGN_SYSTEM.md` | Colours, typography, spacing, components, states, accessibility, responsive rules, **component catalogue** |
| 9 | `docs/NAVIGATION.md` | Screens, routes and arguments, hierarchy diagram, behaviour, adaptive navigation |
| 10 | `docs/FEATURES.md` | Per-feature behaviour, business rules, validation, errors, acceptance criteria (`AC-xx-n`) |
| 11 | `docs/TESTING.md` | Test strategy, the `FX-NOV-2026` financial fixture with hand-verified results, test cases per layer, manual checklists |
| 12 | `docs/ROADMAP.md` | Phases, dependencies, deliverables, completion criteria, scope control |
| 13 | `README.md` | This file |

Created during implementation: `docs/PROGRESS.md` and `docs/DECISIONS.md` (task P1-T01) and `firebase/firestore.rules` (task P12-T01).

**Single sources of truth:** database → `DATABASE.md`; class names → `ARCHITECTURE.md` §5–§8 and `DESIGN_SYSTEM.md` §12; routes → `NAVIGATION.md`; behaviour → `FEATURES.md`. If two documents disagree, stop and ask.

---

## Implementation status

| Phase | Name | Scope | Status |
|---|---|---|---|
| 1 | Foundation and design system | MVP | Complete |
| 2 | Navigation and adaptive UI | MVP | Complete |
| 3 | Domain, Room and repositories | MVP | Complete |
| 4 | Transactions, categories, onboarding | MVP | Complete |
| 5 | Dashboard | MVP | Complete |
| 6 | Budgets | MVP | Complete |
| 7 | Savings | MVP | Complete |
| 8 | History and filtering (T01 first, then Phase 8B, then T02–T07) | MVP | Complete |
| 8B | **Archive (recoverable delete)** — before P8-T02 | MVP | Complete |
| 9 | PDF, Excel, CSV export | MVP | Complete |
| 11 | Offline testing, reliability, local backup | MVP | Complete |
| 12 | Accounts: Firebase Auth, sign-in/register, greeting by name | Full release | Complete |
| 13 | Cloud sync: Room-first, Firestore | Full release | Complete |
| 14 | Final testing and release | MVP / full release | Complete |
| 10 | Finance Journal | Optional, postponed | Not scheduled |

Update this table at every phase gate (`docs/IMPLEMENTATION_PLAN.md` §8).

---

## Key assumptions (confirm or change before starting; details in `docs/PROJECT_OVERVIEW.md` §11)

Name **Kaban** and package `com.kaban.app` · one currency per install chosen at onboarding (PHP default) · no future-dated transactions · savings deposits reduce the available balance · monthly budget edits are versioned · light and dark themes, English only · Auto Backup allowed with explicit rules · Navigation Compose · real `.xlsx` required (CSV is the fallback) · delete = archive · accounts and sync are in scope but built after the offline core (Firestore, last-write-wins; Google + email, Facebook optional; import/delete-all disabled while signed in) · notes: a note field on every transaction in the MVP, a plain-text Journal only if approved later.

## Documentation validation performed

The package was checked with a script and by recomputation:

* All 13 files exist; every `FILE.md §n` cross-reference points to a real section.
* 117 tasks (including Phase 8B, 12 and 13), sequential numbering per phase, each with Objective, Depends on, Docs, Files, Requirements, Acceptance, Verify; every dependency exists and appears earlier; every task cites at least one document.
* Every feature `F-00…F-15` maps to tasks (`docs/TASKS.md` Appendix A); every `AC-xx-n`, `INV-xx`, `CALC-xx`, `VR-n` referenced anywhere is defined.
* The financial fixture results in `docs/TESTING.md` §4.1 were **recomputed independently** and match.
* Every colour pair in `docs/DESIGN_SYSTEM.md` §3 was **measured** against WCAG AA (the original AshNotes violet failed on its own and was replaced for text/fills).

**Not verifiable at planning time:** that the app compiles (no code exists), the exact library versions and Compose API names in the agent’s Android Studio, and the reliability of the hand-built XLSX in Excel/LibreOffice/Google Sheets (Phase 9 contains the manual checks and a documented fallback).

## Licence and credits

Licence to be chosen by the project owner. Fonts: Bricolage Grotesque and Instrument Sans (SIL Open Font License 1.1). Design ideas credit: AshNotes and Xpensify.
