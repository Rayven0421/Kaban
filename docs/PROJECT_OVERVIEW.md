# PROJECT_OVERVIEW.md — Kaban

**Status:** Product source of truth. Read this first after `AGENTS.md`.
**Related:** `FEATURES.md` (behaviour), `ARCHITECTURE.md` (structure), `ROADMAP.md` (phases).

---

## 1. Product identity

| Item | Value |
|---|---|
| Working name | **Kaban** (Tagalog for “chest” or “coffer”). A working title: confirm the name before publishing (Play Store and trademark check) |
| Tagline | “Know what’s left.” |
| Platform | Native Android, Kotlin, Jetpack Compose, minSdk 26 |
| Application id / package | `com.aetherbyte.kaban` (assumption; change **once**, in task P1-T01, if the owner chooses another handle) |
| Design identity | “Ash and ember”: AshNotes’ dark ash surfaces, violet ember accent, Bricolage Grotesque + Instrument Sans, and the Budget Meter, combined with Xpensify’s polished card dashboard, floating navigation and light/dark themes (`DESIGN_SYSTEM.md`) |
| Origin | A **completely new project**. It reuses the *ideas* and verified patterns of AshNotes (native Android) and Xpensify (web expense tracker). **No source code is copied or merged** |

---

## 2. Purpose

Kaban is an **offline-first personal budget manager** built around one daily question: **“What do I have left to spend, and am I on track?”** It records income, expenses and savings, compares spending with budgets, tracks savings goals, and exports reports.

## 3. Target users

* **Primary:** Filipino college students and early-career workers living on an allowance or monthly salary, using PHP, often with limited or unreliable mobile data.
* **Secondary:** anyone wanting a private budget tracker with no account.
* **Not targeted:** shared household budgets, investment tracking, bank linking, multi-currency travellers.

## 4. Core problems solved

| Problem | How Kaban solves it |
|---|---|
| “I don’t know how much I can still spend.” | Available balance, budget meters with pace, safe daily spend (`FEATURES.md` F-02, F-05) |
| “Saving money looks like spending it.” | Savings goals are tracked separately from expenses and never consume a budget (F-06) |
| “I have no internet / don’t want an account.” | Everything works offline; no account exists (F-12) |
| “I can’t find or trust my records.” | Fast search and filtering; totals computed from the same data as the list (F-07) |
| “I need a report for myself or a class.” | PDF, Excel and CSV exports for any date range (F-08) |
| “I might lose my phone.” | Local JSON backup and restore (F-10) |
| “The app is awkward on my tablet.” | Adaptive layouts instead of a stretched phone UI (`DESIGN_SYSTEM.md` §11) |

---

## 5. Product scope

| Area | MVP | SHOULD (after MVP, if time) | POST-MVP / not scheduled |
|---|---|---|---|
| Onboarding | Currency, optional opening balance | — | Feature tour |
| Dashboard | Balance, month cards, budget overview, daily bar chart, category donut, recent list, month stepper, insight chips | — | Widget |
| Transactions | Add/edit/delete income, expense, savings; categories; description; note; Save & add another; undo | — | Recurring, templates, receipt photos |
| Categories | Create, edit, colour/icon, archive, delete with reassignment | — | Sub-categories, reorder |
| Budgets | Monthly overall and per-category; pace meters; versioned edits | Custom-period budgets | Notifications, rollover, cycle start day |
| Savings | Goals, deposits, withdrawals, progress, archive | — | Auto-contribution rules |
| History | Search, type/category/month filters, sort, paging, two-pane on large screens | Date-range and amount-range filters | Trend chart, saved filters |
| Reports | PDF, Excel (.xlsx), CSV | — | Share-sheet, scheduled reports |
| Backup | Local JSON export/import, delete all data | — | Cloud backup |
| Settings | Theme, About | — | Biometric lock, language |
| Notes | A short note on each transaction | Plain-text Finance Journal (Phase 10) | Rich block editor |
| Cloud | **None** | — | Firebase sign-in, cloud backup, sync |

## 6. MVP requirements

The MVP is **Phases 1–9, the backup part of Phase 11, and Phase 13** (`ROADMAP.md`). It is complete when **all** of these hold:

1. A user can finish onboarding and record income, expenses and savings (create, edit, delete with undo).
2. Categories can be managed; defaults are seeded once and never re-created.
3. The Dashboard shows correct balance, month totals, budget progress, charts and recent transactions.
4. Monthly overall and category budgets work with correct progress and pace.
5. Savings goals work with deposits and withdrawals and never overdraw.
6. History supports search, filtering, sorting and paging with consistent counts.
7. PDF, Excel and CSV exports match the app’s figures.
8. Backup export/import (replace and merge) is lossless and validated.
9. The app is fully usable offline and declares no `INTERNET` permission.
10. Layouts are adaptive at Compact, Medium and Expanded widths and in phone landscape.
11. Acceptance criteria `AC-xx-n` for all MVP features pass, and `./gradlew verifyRules test lint` is clean.

**Achievability:** the scope was sized for a solo college developer working with a coding agent: one module, two use cases, three custom charts, no network layer, no cloud. Items likely to consume time are flagged in `IMPLEMENTATION_PLAN.md` §6 (XLSX writer, PDF layout, History paging, adaptive layouts), each with a fallback.

---

## 7. Decision: the role of notes

Question: should AshNotes’ block-based note editor be retained, integrated, or postponed?

| Option | Advantages | Disadvantages | Effort |
|---|---|---|---|
| A. Remove notes entirely | Sharpest focus, least risk | Loses the AshNotes link; no place for free text | None |
| B. Keep the block editor as a separate feature | Reuses finished work | Largest and most complex module (7 block types, 50-step undo, autosave, ~47 operation tests); its rich-text spans and several block types were **never completed** per the AshNotes report; makes Kaban feel like two apps; competes with finance work for time | High |
| C. Finance journal (plain-text entries) | Fits the theme; small; searchable | Another screen, table and migration | Low–medium |
| D. Integrate into records (a note on each transaction) | Almost free; improves history | Not a standalone notebook | Very low |

**Decision:** **D is in the MVP** (the `note` field, up to 1,000 characters, on every transaction). **C is optional and postponed** (Phase 10, behind `FeatureFlags.JOURNAL`, built only after the MVP is complete and the owner approves). **B is rejected** for this project; if wanted later, it is a separate post-release milestone that adds a `content_json` column to `journal_entries` through a normal migration. **A is the fallback** if the schedule slips. Notes must never compromise the finance application.

---

## 8. Non-goals

* Merging or copying AshNotes/Xpensify source code.
* Multi-currency, bank or SMS import, shared budgets, investments, debt tracking, OCR.
* A custom server, user accounts, or any required network access.
* The AshNotes block editor, workspaces, Firestore full-dump backup, `sync_queue`/`sync_metadata` tables.
* Web technologies: Next.js, React, Tailwind, Clerk, Turso (Xpensify’s stack).
* Dynamic colour (Material You), multi-module builds, Apache POI, SQLCipher, Firebase Analytics.
* Anything under POST-MVP in §5 unless the owner schedules it.

---

## 9. Key architectural decisions (summary; details in `ARCHITECTURE.md` §12)

| Id | Decision |
|---|---|
| AD-1 | Single module `:app`; layered packages (domain / data / presentation) |
| AD-2 | MVVM; only two use cases (`ObserveDashboardUseCase`, `BuildReportUseCase`); ViewModels call repositories for plain CRUD |
| AD-3 | Income, expense and savings movements share one `transactions` table; savings never count as expenses |
| AD-4 | Money = `Long` minor units; dates = local ISO dates; ids = UUID strings; derived values are never stored |
| AD-5 | Offline-only MVP; no `INTERNET` permission; no Firebase in the build |
| AD-6 | Editors are dialog destinations (full screen on Compact, centred card elsewhere) — a deliberate simplification of a bottom sheet |
| AD-7 | Adaptive navigation: floating bar → rail → sidebar chosen by one `KabanLayout` object |
| AD-8 | Custom Canvas charts; in-house XLSX writer behind `ReportExporter` |
| AD-9 | Hilt, Room (exported schemas, no destructive migration), DataStore, Navigation Compose with type-safe routes, Paging 3 for History only |

---

## 10. Source project audit

Source: the two analysis reports only. Neither report ran a build or tests, so “Verified” means “confirmed by reading source”, not “known to compile or pass”. Status tags: **[V]** implemented in source · **[P]** partial or flawed · **[X]** claimed or planned but absent · **[NEW]** new in Kaban.

### 10.1 AshNotes (native Android, Kotlin)

| Capability | Status | Kaban verdict |
|---|---|---|
| Design tokens (Color, Type, Spacing, Shape) | [V] | **Keep** and extend with a light theme |
| `BudgetMeter` with pace tick, reduced-motion, semantics | [V] | **Keep** (re-specified in `DESIGN_SYSTEM.md` §8.6) |
| Money as `Long` minor units, BigDecimal parsing, `BudgetCalculator` (11 tests) | [V] | **Keep the approach**; rewritten currency-aware (`MoneyParser`, `BudgetCalculator`) |
| Room + Hilt + StateFlow UiState, WhileSubscribed(5 s) | [V] | **Keep the pattern** |
| Type-safe Navigation Compose, tab state save/restore | [V] | **Keep the approach** |
| Non-destructive migrations, committed schema JSON, `MigrationTest` (never run on a device) | [V] | **Keep the practice** — and actually run the tests |
| Expense CRUD with undo, date-grouped list, ranked category bars | [V] | **Rework** (income/savings added, DB-side filtering) |
| Budget create/read/update, no delete/archive UI | [P] | **Rework** with full lifecycle |
| Block-based note editor | [V] (rich-text spans never rendered; Code/Table/Image/Budget blocks absent) | **Do not carry over** (§7) |
| Workspaces | [V] with a phantom-workspace bug | **Drop** |
| Firebase Auth (email, Google) | [V] | **Post-MVP** only |
| Manual Firestore full-dump backup / insert-only restore | [V] flawed (blind overwrite) | **Drop**; replaced by validated local JSON backup |
| `sync_queue`/`sync_metadata`, WorkManager sync | [X] dead code | **Drop** |
| Biometric lock (no auto re-lock) | [P] | **Post-MVP** |
| Local JSON export/import | [X] (disabled row) | **Build new** (F-10) |
| Responsive/tablet layouts; light theme | [X] | **Build new** |
| AGENTS.md / GEMINI.md / DESIGN.md practice | [V] | **Keep the practice**; documents must match code |

**Problems not to repeat:** a keystore password fallback committed to a public repo; `allowBackup=true` with empty rules; debug/alpha builds signed with the release key; swallowed exceptions and unseen error states; no foreign keys; corrupt data silently overwritten; hard-coded strings; duplicated default-category list; a fresh clone that cannot build; mismatched Kotlin/KSP versions and stale dependency pins; over-broad R8 keep rules; a tautological test; documents that contradict the code.

### 10.2 Xpensify (Next.js web app)

| Capability | Status | Kaban verdict |
|---|---|---|
| Dashboard: greeting, 3 summary cards, daily bar graph, donut, recent 5 | [V] | **Adopt** layout, extended with income, savings, budget |
| Add-expense dialog with batch mode | [V] | **Adopt** as “Save & add another” |
| Edit/delete with confirmation | [V] | **Adopt** (undo instead of confirm for single deletes) |
| History: month browsing, debounced search, sort, trend chart, donut stats | [V] | **Adopt** (trend chart post-MVP) |
| Category filter chips | [P] (client-side over ≤ 500 rows; server filter never wired) | **Rework**: one DB query for everything |
| Pagination | [P] (count and pages disagree when capped) | **Rework**: Paging 3 with count from the same query |
| Floating pill nav and expanding side rail | [V] | **Adopt and translate** (§11 of the design system) |
| Light/dark themes; skeleton loaders; accessibility semantics | [V] | **Adopt** |
| Money as integer centavos | [V] | Same as AshNotes; **keep** |
| Custom date picker clamped to the last 3 years | [V] with bug | **Replace** with the Material 3 date picker |
| Categories management, settings, account deletion | [X] placeholders | **Build new** |
| Budgets, income, export, recurring | [X] | **Build new** (recurring post-MVP) |
| Database schema | not in repo (inferred) | Not authoritative; Kaban’s schema is original (`DATABASE.md`) |
| Next.js/React/Tailwind/Clerk/Turso/server actions | [V] | **Drop** |

**Problems not to repeat:** orphaned category filter; filtering over a capped subset; count mismatch; silent date clamping; default categories re-seeded when the table is empty; amount parsing accepting `1e5` and rounding sub-cent values; duplicated constants (`MAX_CENTS` three times, two `niceMax`, two `peso()`); zero tests; no migrations; stale README.

### 10.3 Missing from both projects (all **[NEW]** in Kaban)
Income tracking · savings goals · category management UI · budget lifecycle UI · PDF export · Excel export · local backup/restore · onboarding and currency setup · adaptive layouts · light theme for the native app · UI tests · accessible chart alternatives · delete-all-data.

---

## 11. Assumptions and unresolved decisions

These assumptions were taken so the coding agent has no ambiguity. **If the project owner decides otherwise, update the listed documents before implementation.**

| Id | Assumption | Documents affected if changed |
|---|---|---|
| A-1 | Name “Kaban”, package `com.aetherbyte.kaban` | All (search/replace) |
| A-2 | One currency per install, chosen at onboarding from PHP, USD, EUR, GBP, JPY; PHP default | `DATABASE.md` §11, F-01 |
| A-3 | No future-dated transactions | `DATABASE.md` INV-05, F-03 |
| A-4 | Savings deposits reduce the available balance | `DATABASE.md` CALC-05 |
| A-5 | Monthly budget edits are versioned | `DATABASE.md` §9.3, F-05 |
| A-6 | Budget cycle start day (mid-month pay) is not in the MVP | F-05 |
| A-7 | Light and dark themes both; English only (strings externalised so Filipino can be added) | `DESIGN_SYSTEM.md` |
| A-8 | Auto Backup allowed for the database and preferences with explicit rules (`IMPLEMENTATION_PLAN.md` task P11-T05) | Manifest, `res/xml` |
| A-9 | Navigation Compose (not Navigation 3) | `NAVIGATION.md` |
| A-10 | Real `.xlsx` is required; CSV is the fallback if the in-house writer proves unreliable | F-08, `IMPLEMENTATION_PLAN.md` §6 |
| A-11 | Cloud sign-in/backup/sync are post-MVP and have **no** tasks in `TASKS.md` | `ROADMAP.md` |
| A-12 | The teammate who owns Xpensify has agreed to the reuse of its layout ideas and palette references; credit them in the About screen if desired | `FEATURES.md` F-09 |

---

## 12. Glossary

| Term | Meaning |
|---|---|
| Minor units | The smallest currency unit (centavos for PHP). All money is stored as `Long` minor units |
| Available balance | All-time income − expenses − savings deposits + savings withdrawals (CALC-05) |
| Total funds | Available balance + total savings |
| Opening balance | An ordinary INCOME transaction in the system category “Opening balance”; counted in the balance, not in monthly income |
| Pace | Percent of budget used compared with the share of the period elapsed (CALC-16/17) |
| Safe daily spend | Remaining overall budget divided by days left (CALC-18) |
| Compact / Medium / Expanded | Window width classes (< 600, 600–839, ≥ 840 dp) |
| Editor | A create/edit form shown as a dialog destination |
