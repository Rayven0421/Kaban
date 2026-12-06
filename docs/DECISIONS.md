# DECISIONS.md — Kaban Architectural Decisions and Assumptions Log

This document records approved architectural decisions and pending project assumptions.

## Architectural Decisions

| Id | Date | Decision | Reason |
|---|---|---|---|
| AD-1 | 2026-03-09 | Single module `:app`; layered packages (domain / data / presentation) | Simple architecture sized for solo development; clean boundaries without multi-module build overhead. |
| AD-2 | 2026-03-09 | MVVM; only two use cases (`ObserveDashboardUseCase`, `BuildReportUseCase`); ViewModels call repositories for plain CRUD | Avoids over-engineering use cases for simple CRUD operations while encapsulating complex calculations in domain models and multi-source observations in targeted use cases. |
| AD-3 | 2026-03-09 | Income, expense and savings movements share one `transactions` table; savings never count as expenses | Unified movement ledger simplifies balance and history queries while maintaining strict accounting separation for savings goals. |
| AD-4 | 2026-03-09 | Money = `Long` minor units; dates = local ISO dates; ids = UUID strings; derived values are never stored | Prevents floating point rounding errors; deterministic string/date storage; immutable primary keys; consistent computation from single source of truth. |
| AD-5 | 2026-03-09 | Offline-only MVP; no `INTERNET` permission; no Firebase in the build | Eliminates remote failure modes, backend costs, latency, and privacy concerns for target users with unreliable data. |
| AD-6 | 2026-03-09 | Editors are dialog destinations (full screen on Compact, centred card elsewhere) — a deliberate simplification of a bottom sheet | Simplifies navigation state management and window size adaptation without bottom sheet layout glitches across form factors. |
| AD-7 | 2026-03-09 | Adaptive navigation: floating bar → rail → sidebar chosen by one `KabanLayout` object | Provides top-tier adaptive layout behavior across Compact, Medium, and Expanded screen sizes based on centralized layout rules. |
| AD-8 | 2026-03-09 | Custom Canvas charts; in-house XLSX writer behind `ReportExporter` | Keeps app footprint lightweight without third-party chart library or heavy office library dependencies. |
| AD-9 | 2026-03-09 | Hilt, Room (exported schemas, no destructive migration), DataStore, Navigation Compose with type-safe routes, Paging 3 for History only | Modern Android Jetpack tech stack ensuring maintainability, compile-time safety, and reliable offline persistence. |

## Pending Assumptions

| Id | Assumption | Status | Documents affected if changed |
|---|---|---|---|
| A-1 | Name “Kaban”, package `com.aetherbyte.kaban` | Assumed | All (search/replace) |
| A-2 | One currency per install, chosen at onboarding from PHP, USD, EUR, GBP, JPY; PHP default | Assumed | `DATABASE.md` §11, F-01 |
| A-3 | No future-dated transactions | Assumed | `DATABASE.md` INV-05, F-03 |
| A-4 | Savings deposits reduce the available balance | Assumed | `DATABASE.md` CALC-05 |
| A-5 | Monthly budget edits are versioned | Assumed | `DATABASE.md` §9.3, F-05 |
| A-6 | Budget cycle start day (mid-month pay) is not in the MVP | Assumed | F-05 |
| A-7 | Light and dark themes both; English only (strings externalised so Filipino can be added) | Assumed | `DESIGN_SYSTEM.md` |
| A-8 | Auto Backup allowed for the database and preferences with explicit rules (`IMPLEMENTATION_PLAN.md` task P11-T05) | Assumed | Manifest, `res/xml` |
| A-9 | Navigation Compose (not Navigation 3) | Assumed | `NAVIGATION.md` |
| A-10 | Real `.xlsx` is required; CSV is the fallback if the in-house writer proves unreliable | Assumed | F-08, `IMPLEMENTATION_PLAN.md` §6 |
| A-11 | Cloud sign-in/backup/sync are post-MVP and have **no** tasks in `TASKS.md` | Assumed | `ROADMAP.md` |
| A-12 | The teammate who owns Xpensify has agreed to the reuse of its layout ideas and palette references; credit them in the About screen if desired | Assumed | `FEATURES.md` F-09 |
