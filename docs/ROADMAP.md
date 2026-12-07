# ROADMAP.md — Kaban Development Roadmap

**Status:** Phase plan and completion criteria. A phase is complete only when every criterion below is **ticked with evidence** in `docs/PROGRESS.md` (see the phase gate in `IMPLEMENTATION_PLAN.md` §8). Tasks are defined in `TASKS.md`.
**Related:** `FEATURES.md` (acceptance criteria `AC-xx-n`), `PROJECT_OVERVIEW.md` §6 (MVP definition).

---

## 1. Overview

| Phase | Name | Size* | Scope | Tasks |
|---|---|---|---|---|
| 1 | Project foundation and design system | M | MVP | P1-T01…T10 |
| 2 | Navigation and adaptive UI | M | MVP | P2-T01…T08 |
| 3 | Domain, Room database and repositories | L | MVP | P3-T01…T12 |
| 4 | Transactions, categories, onboarding | L | MVP | P4-T01…T10 |
| 5 | Dashboard and calculations | M | MVP | P5-T01…T07 |
| 6 | Budget management | M | MVP (custom periods: SHOULD) | P6-T01…T07 |
| 7 | Savings management | M | MVP | P7-T01…T05 |
| 8 | History and filtering | L | MVP (range filters: SHOULD) | P8-T01…T07 |
| 9 | PDF, Excel and CSV export | L | MVP | P9-T01…T08 |
| 10 | Finance Journal | S–M | **Optional, postponed** | P10-T01…T04 |
| 11 | Offline testing, data reliability, local backup | M | MVP | P11-T01…T07 |
| 12 | Cloud integration | — | **Post-MVP, not scheduled, no tasks** | — |
| 13 | Final testing and release preparation | M | MVP | P13-T01…T05 |

\*S ≈ a few days, M ≈ about a week, L ≈ one to two weeks of part-time student effort. These are rough relative sizes, not commitments; the owner decides the calendar.

**MVP = Phases 1–9, 11 and 13.** Phase 10 and Phase 12 never block the MVP.

**Order rule:** phases run strictly in numeric order, except that (a) Phase 3 starts only after task P2-T03 (preferences) exists, because `TransactionRepositoryImpl` needs `PreferencesRepository`, and (b) the optional Phase 10 runs, if approved, **after** Phase 11 (`TASKS.md` lists it there).

```mermaid
gantt
    title Kaban phases (relative order, not dates)
    dateFormat  X
    axisFormat  %s
    section Foundation
    P1 Foundation + design system     :p1, 0, 2
    P2 Navigation + adaptive UI       :p2, after p1, 2
    P3 Domain + Room + repositories   :p3, after p2, 3
    section Core features
    P4 Transactions + categories      :p4, after p3, 3
    P5 Dashboard                      :p5, after p4, 2
    P6 Budgets                        :p6, after p5, 2
    P7 Savings                        :p7, after p6, 2
    P8 History + filtering            :p8, after p7, 3
    section Output and safety
    P9 Export                         :p9, after p8, 3
    P11 Reliability + backup          :p11, after p9, 2
    P13 Release                       :p13, after p11, 2
    section Optional
    P10 Journal (postponed)           :crit, p10, after p11, 1
```

---

## 2. Phases

### Phase 1 — Project foundation and design system
* **Goals:** a clean, reproducible project and the visual language everything else uses.
* **Tasks:** P1-T01 baseline docs; T02 Gradle and dependencies; T03 application shell; T04 fonts and typography; T05 colours, shapes, spacing, theme + contrast test; T06 core common types; T07 money parsing and formatting; T08 base components; T09 `BudgetMeter`; T10 `verifyRules`.
* **Dependencies:** manual steps H-1…H-6 (`IMPLEMENTATION_PLAN.md` §2.1).
* **Deliverables:** buildable project; theme in light and dark; money logic with tests; component previews; `verifyRules`; `PROGRESS.md` and `DECISIONS.md`.
* **Completion criteria**
  - [ ] A fresh clone runs `./gradlew verifyRules test lint assembleDebug` successfully with **no git-ignored file present**.
  - [ ] No colour hex literal outside the allowed files (VR-7); fonts bundled.
  - [ ] `ContrastTest` passes for every pair in `DESIGN_SYSTEM.md` §3.
  - [ ] `MoneyParser` and `MoneyFormatter` pass every row of `TESTING.md` §3.1–3.2.
  - [ ] Every base component has light and dark previews.
  - [ ] No keystore, secret or Firebase file in the repository; no `INTERNET` permission.

### Phase 2 — Navigation and adaptive UI
* **Goals:** the complete application shell, adaptive from day one.
* **Tasks:** P2-T01 layout rules; T02 routes and destinations; T03 preferences; T04 chrome components and top bar; T05 scaffold and editor container; T06 NavHost, `MainViewModel`, `MainActivity` wiring; T07 More, Settings, About; T08 navigation tests and previews.
* **Dependencies:** Phase 1.
* **Deliverables:** a navigable app with placeholder screens, theme setting, adaptive chrome.
* **Completion criteria**
  - [ ] AC-00-1…AC-00-7.
  - [ ] `LayoutRules` tests (`TESTING.md` §3.6) and navigation tests (`TESTING.md` §7) pass.
  - [ ] Live resize on the resizable emulator swaps chrome without losing state (manual, recorded).
  - [ ] AC-09-1…AC-09-4 (More, Settings, About).

### Phase 3 — Domain, Room database and repositories
* **Goals:** the complete, tested persistence layer and business logic.
* **Tasks:** P3-T01 models; T02 validators; T03 calculators; T04 entities and database; T05 seeding; T06 categories; T07 transaction DAO (CRUD and aggregates); T08 transaction DAO (history); T09 transaction repository; T10 budgets; T11 savings; T12 DI, fakes, fixtures, integrity tests.
* **Dependencies:** Phase 1 and task P2-T03.
* **Deliverables:** schema JSON v1; all repositories; fakes and `TestFixtures`.
* **Completion criteria**
  - [ ] Every row of `TESTING.md` §3.3–3.5 and §6 passes; instrumented tests were **run** and recorded.
  - [ ] Fixture figures of `TESTING.md` §4.1 are reproduced by DAO/repository tests.
  - [ ] INV-01…INV-16 each covered by at least one test.
  - [ ] `app/schemas/com.aetherbyte.kaban.data.local.KabanDatabase/1.json` committed; no destructive migration (VR-1); `domain` has no Android imports (VR-5).

### Phase 4 — Transactions, categories, onboarding
* **Goals:** record and manage money end to end.
* **Tasks:** P4-T01 input components; T02 category and transaction components; T03 categories list; T04 category editor; T05 transaction editor ViewModel; T06 transaction editor screen and Add wiring; T07 temporary transaction list; T08 onboarding; T09 ViewModel tests; T10 UI tests.
* **Dependencies:** Phases 2 and 3.
* **Deliverables:** working data entry, category management, onboarding, a basic list.
* **Completion criteria**
  - [ ] AC-01-1…5, AC-03-1…9, AC-04-1…7.
  - [ ] ViewModel tests of `TESTING.md` §5 (editor, categories, onboarding) and UI tests of §8 (editor) pass.
  - [ ] No error is swallowed (forced-failure test shows the banner).

### Phase 5 — Dashboard and calculations
* **Goals:** the home screen that answers “what is left?”.
* **Tasks:** P5-T01 `BarChart`; T02 `DonutChart`; T03 `ObserveDashboardUseCase`; T04 `DashboardViewModel`; T05 dashboard UI (compact); T06 adaptive dashboard; T07 UI tests.
* **Dependencies:** Phase 4.
* **Deliverables:** live dashboard at three widths.
* **Completion criteria**
  - [ ] AC-02-1, AC-02-3…7 (AC-02-2 budget figures are completed in Phase 6).
  - [ ] Chart tests (`ChartMath`) pass; dashboard UI tests of §8 pass.
  - [ ] Dashboard opens without visible jank on the emulator with the fixture data.

### Phase 6 — Budget management
* **Goals:** limits, progress and pace.
* **Tasks:** P6-T01 `BudgetsViewModel`; T02 `BudgetCard` and `BudgetsScreen`; T03 `BudgetEditorViewModel`; T04 `BudgetEditorScreen`; T05 dashboard budget wiring; T06 (SHOULD) custom-period budgets; T07 tests.
* **Dependencies:** Phase 5.
* **Deliverables:** Budgets screen, editor, dashboard budget card with real data.
* **Completion criteria**
  - [ ] AC-05-1…7 (AC-05-8 only if T06 is done) and AC-02-2.
  - [ ] Budget tests of `TESTING.md` §3.5, §5, §6 pass.

### Phase 7 — Savings management
* **Goals:** goals that stay separate from spending.
* **Tasks:** P7-T01 savings list; T02 goal editor; T03 goal detail; T04 ViewModel tests; T05 UI tests.
* **Dependencies:** Phases 4 and 5.
* **Deliverables:** Savings screens and detail.
* **Completion criteria**
  - [ ] AC-06-1…6.
  - [ ] Atomicity tests of `TESTING.md` §6 (savings) still pass.

### Phase 8 — History and filtering
* **Goals:** find anything quickly and trust the numbers.
* **Tasks:** P8-T01 ViewModel and filter state; T02 list UI; T03 search and filter UI; T04 adaptive layout and two-pane; T05 cross-links; T06 (SHOULD) range filters; T07 tests.
* **Dependencies:** Phases 4, 6, 7.
* **Deliverables:** the real Transactions screen replacing the temporary one.
* **Completion criteria**
  - [ ] AC-07-1…8 (AC-07-9 only if T06 is done).
  - [ ] Count consistency test passes for every filter and for 1,500 rows.
  - [ ] Filter state survives rotation and process death (manual + ViewModel test).

### Phase 9 — PDF, Excel and CSV export
* **Goals:** shareable reports that agree with the app.
* **Tasks:** P9-T01 report model and use case; T02 CSV; T03 XLSX; T04 PDF; T05 exporter and DI; T06 `ReportsViewModel`; T07 `ReportsScreen`; T08 manual verification.
* **Dependencies:** Phases 5 and 8.
* **Deliverables:** Reports screen with three working exports.
* **Completion criteria**
  - [x] AC-08-1…6.
  - [x] Export tests of `TESTING.md` §10 pass; the XLSX opens without a repair prompt in **Excel, LibreOffice and Google Sheets** (each ticked in `PROGRESS.md`).
  - [ ] If the XLSX cannot be made reliable, the owner has decided (and `DECISIONS.md` records) to ship CSV only; the criterion for Excel is then waived **by that decision only**.

### Phase 10 — Finance Journal (OPTIONAL, POSTPONED)
* **Goals:** a small plain-text journal that does not affect finance code.
* **Tasks:** P10-T01 migration 1 → 2; T02 repository; T03 list and flag; T04 editor and backup inclusion.
* **Dependencies:** Phase 11 complete **and owner approval**.
* **Deliverables:** Journal under More, behind `FeatureFlags.JOURNAL`.
* **Completion criteria**
  - [ ] AC-11-1…3.
  - [ ] Setting the flag to `false` removes all entry points; app builds and runs.

### Phase 11 — Offline testing, data reliability, local backup
* **Goals:** prove the offline-first claim and protect user data.
* **Tasks:** P11-T01 backup model and serializer; T02 validator; T03 repository implementation; T04 Backup & Restore screen; T05 backup rules and manifest check; T06 `DebugDataSeeder` and performance; T07 offline script, error audit, migration chain.
* **Dependencies:** Phases 3–9 (and 10 if built).
* **Deliverables:** Backup screen; offline test results; performance results.
* **Completion criteria**
  - [ ] AC-10-1…5 and AC-12-1…3.
  - [ ] `TESTING.md` §9, §11, §12.1 results recorded; manual offline script of §9.2 passed.
  - [ ] No empty catch (VR-4); migration test chain passes on an emulator.

### Phase 12 — Cloud integration (POST-MVP, not scheduled)
Not part of the MVP and **has no tasks**. If the owner later wants it, the plan is:
1. Firebase Auth (email/password and Google) in Settings, optional.
2. Manual cloud backup of the same validated JSON snapshot, with a warning before overwriting a newer remote snapshot.
3. Record-level synchronisation only if clearly justified (needs `deleted_at` tombstones, `last_synced_at`, WorkManager).

Preconditions: UUID keys and `updated_at` columns already exist (they do). Firebase code would live in `data/cloud/` behind interfaces; the app must build and run without the Firebase config file; check current Firebase plan requirements before choosing a storage product.

### Phase 13 — Final testing and release preparation
* **Goals:** a releasable, documented app.
* **Tasks:** P13-T01 regression; T02 accessibility pass; T03 adaptive pass; T04 release build and icon; T05 documentation reconciliation.
* **Dependencies:** all MVP phases.
* **Deliverables:** signed (or signable) release build, final report in `PROGRESS.md`.
* **Completion criteria**
  - [ ] All MVP acceptance criteria `AC-00…AC-12` (except waived/optional ones) ticked with evidence.
  - [ ] Release build installs and passes the smoke test (add, edit, delete, budget, goal, export, backup and restore).
  - [ ] `TESTING.md` §12.2 and §12.3 recorded.
  - [ ] No `PlaceholderScreen` remains; `README.md` status table is accurate; every document matches the code.

---

## 3. Scope control

* The MVP never waits for SHOULD, optional or post-MVP items.
* A SHOULD task is started only when **all** MVP phases up to the current one are complete and the owner agrees.
* If time runs short, drop in this order: P6-T06, P8-T06, Phase 10, then (with owner decision) the Excel export (keep CSV).
