# TESTING.md — Kaban Testing Strategy

**Status:** Source of truth for what is tested, how, and the expected results.
**Related:** `FEATURES.md` (acceptance criteria `AC-xx-n`), `DATABASE.md` (`CALC-xx`, `INV-xx`), `ARCHITECTURE.md` (class names).

---

## 1. Strategy and rules

| Rule | Detail |
|---|---|
| Tests are written **with** the feature | A task is not finished until its tests exist and pass |
| Tests must call production code | No test may re-implement the logic it checks (a tautological test proves nothing) |
| Fakes over mocks | Hand-written fakes in `app/src/test/java/com/kaban/app/fakes/` |
| Deterministic time | Inject a fixed `Clock`; never read the real time |
| Run, then record | Instrumented tests must actually be **run on an emulator or device**; record command, date and result in `docs/PROGRESS.md` |
| Every bug fix adds a regression test | |
| Test names cite ids | For example `` `CALC-17 over pace when fraction exceeds elapsed by more than 0_05` `` |

### 1.1 Layers

| Layer | Source set | Tools | Covers |
|---|---|---|---|
| Domain unit | `src/test` (JVM) | JUnit 4 | Money, validators, calculators, `PeriodResolver`, `LayoutRules`, `ChartMath`, backup serializer/validator, XLSX/CSV writers |
| ViewModel | `src/test` (JVM) | JUnit 4, `kotlinx-coroutines-test`, Turbine, fakes | State, errors, undo, debounce |
| Room / repository | `src/androidTest` | AndroidX Test, in-memory Room | DAOs, repositories, foreign keys, atomicity, seeding |
| Migration | `src/androidTest` | `MigrationTestHelper` | Schema versions |
| Compose UI | `src/androidTest` | Compose UI test | Stateless `XContent` composables, adaptive chrome, navigation |
| PDF export | `src/androidTest` | `PdfRenderer` | `PdfReportWriter` (needs `android.graphics`) |
| Manual | checklists below | emulator, TalkBack | Offline, accessibility, adaptive matrix, XLSX in real apps |

### 1.2 Shared test support (created in task P3-T12)

`fakes/`: `FakeTransactionRepository`, `FakeCategoryRepository`, `FakeBudgetRepository`, `FakeSavingsRepository` (created in P3-T12), `FakePreferencesRepository` (P2-T06), `FakeReportExporter` (P9-T01), `FakeDataManagementRepository` (P11-T01), `FixedClock(date)`, `MainDispatcherRule`, `TestFixtures` (the §4 dataset as domain objects and as `TransactionInput`s), `TestDatabaseRule` (in-memory `KabanDatabase`, androidTest). A fake repository holds in-memory lists, exposes `MutableStateFlow`s, and has a `failNext: AppError?` property so tests can force failures.

---

## 2. Verification commands

(On Windows use `gradlew.bat` instead of `./gradlew`.)

| Purpose | Command |
|---|---|
| Architecture rules | `./gradlew verifyRules` |
| JVM unit tests | `./gradlew test` |
| Lint | `./gradlew lint` |
| Instrumented tests (emulator/device connected) | `./gradlew connectedDebugAndroidTest` |
| Debug build | `./gradlew assembleDebug` |
| Release build | `./gradlew assembleRelease` |
| Everything quick | `./gradlew verifyRules test lint` |

---

## 3. Domain unit tests

### 3.1 `MoneyParser` (task P1-T07)

PHP (`fractionDigits = 2`) unless stated. Expected = `Success(minor)` or `Failure(error)`.

| Input | Expected |
|---|---|
| `150` | Success 15000 |
| `150.5` | Success 15050 |
| `150.50` | Success 15050 |
| `0.10` | Success 10 |
| `1,250.50` | Success 125050 |
| `.5` | Success 50 |
| `5.` | Success 500 |
| `  42 ` | Success 4200 |
| `` (empty) and `   ` | Failure `AMOUNT_REQUIRED` |
| `abc`, `1e5`, `-5`, `+5`, `1.2.3`, `1 000`, `.` | Failure `AMOUNT_INVALID_FORMAT` |
| `10.500`, `0.005` | Failure `AMOUNT_TOO_MANY_DECIMALS` |
| `0`, `0.00` | Failure `AMOUNT_NOT_POSITIVE` |
| `10000000`, `10000000.00` | Success 1000000000 |
| `10000000.01` | Failure `AMOUNT_TOO_LARGE` |
| `99999999999999999999` | Failure `AMOUNT_TOO_LARGE` (no overflow, no crash) |
| Sum check: parse `0.10` + parse `0.20` | equals parse `0.30` (30) |
| JPY `100` | Success 100 |
| JPY `100.5` | Failure `AMOUNT_TOO_MANY_DECIMALS` |
| JPY `10000000` | Success 10000000 |
| JPY `10000001` | Failure `AMOUNT_TOO_LARGE` |

### 3.2 `MoneyFormatter`

| Call | Expected |
|---|---|
| `format(150050, PHP)` | `₱1,500.50` |
| `format(0, PHP)` | `₱0.00` |
| `format(100, PHP)` | `₱1.00` |
| `format(1000000000, PHP)` | `₱10,000,000.00` |
| `format(1500, JPY)` | `¥1,500` |
| `formatSigned(25050, EXPENSE, PHP)` | `−₱250.50` (U+2212) |
| `formatSigned(100000, INCOME, PHP)` | `+₱1,000.00` |
| `formatSigned(200000, SAVINGS_DEPOSIT, PHP)` | `₱2,000.00` (no sign) |
| `formatCompact(120000, PHP)` | `₱1.2K` |
| `formatCompact(100000, PHP)` | `₱1K` |
| `formatCompact(150000000, PHP)` | `₱1.5M` |
| `formatCompact(25050, PHP)` | `₱251` (250.50 rounds half-up) |
| `toInputText(125050, PHP)` | `1250.50` |
| `toInputText(1500, JPY)` | `1500` |

The output must not change when the JVM default locale is changed (test with `Locale.GERMANY` as default).

### 3.3 Validators

**`TransactionValidator`** (today = 2026-11-20, PHP). Each row is one test; expect **exactly** the listed issues.

| Input | Expected issues |
|---|---|
| Valid EXPENSE (amount 25050, today, expense category, kind EXPENSE) | none |
| `amountMinor = null` | `AMOUNT/AMOUNT_REQUIRED` |
| amount 0 | `AMOUNT/AMOUNT_NOT_POSITIVE` |
| amount `max + 1` | `AMOUNT/AMOUNT_TOO_LARGE` |
| `date = null` | `DATE/DATE_REQUIRED` |
| date 2026-11-21 | `DATE/DATE_IN_FUTURE` |
| date 2026-11-20 | none |
| description of 200 characters | none |
| description of 201 characters | `DESCRIPTION/DESCRIPTION_TOO_LONG` |
| note of 1001 characters | `NOTE/NOTE_TOO_LONG` |
| INCOME, `categoryId = null` | `CATEGORY/CATEGORY_REQUIRED` |
| EXPENSE with `categoryKind = INCOME` | `CATEGORY/CATEGORY_KIND_MISMATCH` |
| INCOME with a `goalId` | `GOAL/GOAL_NOT_ALLOWED` |
| SAVINGS_DEPOSIT with `goalId = null` | `GOAL/GOAL_REQUIRED` |
| SAVINGS_WITHDRAWAL with a `categoryId` | `CATEGORY/CATEGORY_NOT_ALLOWED` |
| amount null **and** date null **and** category null (EXPENSE) | all three issues (AMOUNT_REQUIRED, DATE_REQUIRED, CATEGORY_REQUIRED) |

**`CategoryValidator`:** name `"  "` → `NAME/NAME_REQUIRED`; 41 chars → `NAME/NAME_TOO_LONG`; `" Pets "` valid (trimmed length 4).
**`BudgetValidator`:** amount 0 → `AMOUNT/AMOUNT_NOT_POSITIVE`; amount null → `AMOUNT_REQUIRED`; CUSTOM without dates → `PERIOD/PERIOD_REQUIRED`; CUSTOM end before start → `PERIOD/PERIOD_INVALID`; CUSTOM start = end valid.
**`GoalValidator`:** name blank → `NAME_REQUIRED`; target null → `TARGET_AMOUNT/AMOUNT_REQUIRED`; target date = today or earlier → `TARGET_DATE/TARGET_DATE_NOT_FUTURE`; target date tomorrow valid; description 201 chars → `DESCRIPTION/DESCRIPTION_TOO_LONG`.

### 3.4 `PeriodResolver`

| Call | Expected |
|---|---|
| `monthRange(2026-11)` | 2026-11-01 .. 2026-11-30 |
| `totalDays(monthRange(2028-02))` | 29 (leap year) |
| `totalDays(monthRange(2027-02))` | 28 |
| `elapsedDays(range 2026-11, today 2026-11-20)` | 20 |
| today before range start | 0 |
| today after range end | `totalDays` |
| `monthsUntil(2026-11-20, 2027-06-30)` | 7 |
| `monthsUntil(2026-11-20, 2026-11-30)` | 1 (minimum is 1) |
| target earlier than today | 1 |

### 3.5 `BalanceCalculator`, `BudgetCalculator`, `GoalCalculator` (use the §4 fixture)

| Test | Expected |
|---|---|
| CALC-05 available balance for fixture all-time totals | 943950 |
| CALC-06 total savings | 220000 |
| CALC-07 total funds | 1163950 (also = income − expense) |
| All-zero totals | 0, 0, 0 |
| Income 100000, expense 300000, no savings | available −200000 (negative allowed) |
| CALC-13/14/15 overall budget: amount 500000, spent 236050 | remaining 263950; fraction ≈ 0.4721 |
| CALC-16 elapsed, today 2026-11-20 | 20/30 ≈ 0.6667 |
| CALC-17 for the overall budget | `UNDER_PACE` (0.4721 < 0.6667 − 0.05) |
| CALC-17 for the Food budget: amount 100000, spent 66050 | fraction 0.6605; `ON_PACE` |
| CALC-17 pace boundaries (elapsed 0.5): fraction 0.56 / 0.54 / 0.46 / 0.44 | `OVER_PACE` / `ON_PACE` / `ON_PACE` / `UNDER_PACE` |
| CALC-17 spent = amount (100%) at month end (elapsed 1.0) | `ON_PACE` (not over budget) |
| CALC-17 spent = amount + 1 | `OVER_BUDGET`; remaining −1 |
| CALC-17 spent 0 mid-month | `UNDER_PACE`, fraction 0.0 |
| CALC-18 safe daily spend, remaining 263950, today 2026-11-20 | 23995 (floor of 263950 / 11) |
| CALC-18 remaining negative | 0 |
| CALC-18 last day of month, remaining 5000 | 5000 |
| CALC-18 category budget, or today outside the budget range | null |
| CALC-08..11 Laptop: target 4000000, saved 170000 | fraction 0.0425; remaining 3830000; not complete |
| CALC-11 saved = target | complete; remaining 0 |
| CALC-09 saved > target | fraction > 1.0; complete |
| CALC-12 Laptop with target date 2027-06-30, today 2026-11-20 | suggested 547143 (ceil(3830000 / 7)) |
| CALC-12 no target date, or complete | null |

### 3.6 `LayoutRules`, `ChartMath`

| Call | Expected |
|---|---|
| `widthClass` of 599 / 600 / 839 / 840 | COMPACT / MEDIUM / MEDIUM / EXPANDED |
| `heightClass` of 479 / 480 / 899 / 900 | COMPACT / MEDIUM / MEDIUM / EXPANDED |
| `navigationStyle(COMPACT, any)` | FLOATING_BAR |
| `navigationStyle(MEDIUM, COMPACT)`, `(EXPANDED, COMPACT)`, `(MEDIUM, MEDIUM)` | RAIL |
| `navigationStyle(EXPANDED, MEDIUM)` and `(EXPANDED, EXPANDED)` | SIDEBAR |
| `editorPresentation(COMPACT, MEDIUM)` | FULL_SCREEN |
| `editorPresentation(COMPACT, COMPACT)`, `(MEDIUM, any)`, `(EXPANDED, any)` | CENTERED_CARD |
| `dashboardColumns` COMPACT / MEDIUM / EXPANDED | 1 / 2 / 12 |
| `cardGridColumns` COMPACT / MEDIUM / EXPANDED | 1 / 2 / 3 |
| `screenMarginDp` / `gutterDp` COMPACT, MEDIUM, EXPANDED | 16, 24, 32 / 12, 16, 24 |
| `meterStateFor` of 0.5 / 0.8 / 1.0 / 1.01 | NORMAL / WARNING / WARNING / OVER |
| `contentMaxWidthDp` COMPACT / MEDIUM / EXPANDED | null / 840 / 1200 |
| `niceMax` of 0, 1, 3, 6, 120, 250, 501, 150000 | 1, 1, 5, 10, 200, 500, 1000, 200000 |

---

## 4. Financial fixture `FX-NOV-2026`

Used by domain, Room, ViewModel, export and UI tests. Currency PHP. **Fixed clock: 2026-11-20** (zone Asia/Manila). All amounts in minor units.

**Categories used:** `cat_income_opening`, `cat_income_allowance`, `cat_expense_food`, `cat_expense_transport`, `cat_expense_bills` (default seed).
**Goals:** `goal_laptop` “Laptop” target 4000000, target date 2027-06-30; `goal_emergency` “Emergency fund” target 1000000, no date.
**Budgets:** overall MONTHLY 500000 starting 2026-11-01 (no end); Food MONTHLY 100000 starting 2026-11-01.

| # | Date | Type | Category / Goal | Amount |
|---|---|---|---|---|
| 1 | 2026-10-31 | INCOME | Opening balance | 500000 |
| 2 | 2026-11-01 | INCOME | Allowance | 800000 |
| 3 | 2026-11-02 | EXPENSE | Food | 25050 |
| 4 | 2026-11-03 | EXPENSE | Transport | 12000 |
| 5 | 2026-11-05 | EXPENSE | Bills | 150000 |
| 6 | 2026-11-07 | EXPENSE | Food | 31025 |
| 7 | 2026-11-10 | SAVINGS_DEPOSIT | Laptop | 200000 |
| 8 | 2026-11-12 | EXPENSE | Food | 9975 |
| 9 | 2026-11-15 | SAVINGS_DEPOSIT | Emergency fund | 50000 |
| 10 | 2026-11-18 | SAVINGS_WITHDRAWAL | Laptop | 30000 |
| 11 | 2026-11-19 | INCOME | Allowance | 100000 |
| 12 | 2026-11-20 | EXPENSE | Transport | 8000 |

### 4.1 Expected results (verified by hand)

| Figure | Expected (minor units) | Shown as |
|---|---|---|
| November income (CALC-01, opening excluded) | 900000 | ₱9,000.00 |
| November expense (CALC-02) | 236050 | ₱2,360.50 |
| November deposits / withdrawals (CALC-03) | 250000 / 30000 | |
| November net savings (CALC-04) | 220000 | ₱2,200.00 |
| October income (opening excluded) / expense | 0 / 0 | |
| All-time income / expense / deposits / withdrawals | 1400000 / 236050 / 250000 / 30000 | |
| **Available balance** (CALC-05) | 943950 | ₱9,439.50 |
| Total savings (CALC-06) | 220000 | ₱2,200.00 |
| Total funds (CALC-07) | 1163950 | ₱11,639.50 |
| Saved: Laptop / Emergency fund | 170000 / 50000 | ₱1,700.00 / ₱500.00 |
| Expense by category (Nov): Bills / Food / Transport | 150000 / 66050 / 20000 | |
| Daily expense totals (Nov) | 02: 25050 · 03: 12000 · 05: 150000 · 07: 31025 · 12: 9975 · 20: 8000 | |
| Overall budget: spent / remaining / fraction / pace | 236050 / 263950 / 0.4721 / `UNDER_PACE` | ₱2,360.50 of ₱5,000.00 |
| Food budget: spent / remaining / fraction / pace | 66050 / 33950 / 0.6605 / `ON_PACE` | ₱660.50 of ₱1,000.00 |
| Safe daily spend (today 2026-11-20, 11 days left including today) | 23995 | ₱239.95 |
| Laptop: fraction / remaining / suggested monthly | 0.0425 / 3830000 / 547143 | 4% · ₱5,471.43 per month |
| Emergency fund: fraction / remaining | 0.05 / 950000 | 5% |
| Number of rows in November (History, month = 2026-11) | 11 | |
| History summary for November | count 11 · income 900000 · expense 236050 | |

A generator `TestFixtures.generateRows(count, seed)` (debug/test only) produces 10,000- and 50,000-row data sets with a fixed seed for performance tests.

---

## 5. ViewModel tests (JVM, fakes, `MainDispatcherRule`, Turbine)

| ViewModel | Test | Expected |
|---|---|---|
| `TransactionEditorViewModel` | Save valid expense | Repository `add` called once with the parsed `TransactionInput`; screen signals close |
| | Invalid amount `1e5` | Issue `AMOUNT/AMOUNT_INVALID_FORMAT` in state; repository **not** called |
| | Empty form (expense) | Issues for amount and category; nothing saved |
| | Repository returns `Failure(Storage)` | `generalError` = `error_storage`; editor **not** closed; typed data kept |
| | “Save & add another” success | Amount, description, note cleared; type, date, category kept; `addedCount` = 1; not closed |
| | Type change Expense → Income | Selected category cleared |
| | Deposit → Withdrawal | Selected goal kept |
| | Edit mode with unknown id | Error state (NotFound) |
| | Delete in edit mode | `delete` called; a `SnackbarMessage` with an Undo action is posted; invoking the action calls `restore` with the deleted row |
| | Withdrawal rejected (`Conflict(INSUFFICIENT_SAVED)`) | Banner `error_insufficient_saved` |
| `DashboardViewModel` | Initial | `Loading`, then `Content` for the current month |
| | `onPreviousMonth` / `onNextMonth` | Emits for the new month; next disabled at the current month |
| | Use case flow throws | `Error` state; `retry()` re-subscribes and recovers |
| | Empty summary | `Content` with zeros (not `Error`) |
| `TransactionsViewModel` | Typing in search 3 times within 350 ms | Exactly one repository query for the final text (virtual time) |
| | Route arguments `initialType`/`initialCategoryId`/`initialMonth` | Applied once; filter reflects them |
| | Toggle type + category + all-time | `TransactionFilter` built correctly (types set, category set, `dateRange = null`) |
| | `onClearFilters` | Default filter (current month, no query, `DATE_DESC`) |
| | Delete then undo | `delete` then `restore` called |
| | Filter state after `SavedStateHandle` restore | Identical filter |
| `BudgetsViewModel` | Emits progress for selected month; error → `Error` + retry | |
| `BudgetEditorViewModel` | Create overlapping → `Conflict(BUDGET_OVERLAP)` shown; amount change calls `changeMonthlyAmount` with the chosen month | |
| `SavingsViewModel`, `GoalDetailViewModel` | Archived hidden unless `showArchived`; delete shows confirmation data (N rows, ₱X) before calling `delete` | |
| `CategoriesViewModel` | Delete unused → `delete(id, null)`; in use → requires `reassignToId`; protected category → `error_category_protected` | |
| `OnboardingViewModel` | Amount 5000 → `setCurrency`, `add(INCOME opening)`, `setOnboardingCompleted` in that order | |
| | `add` fails | Flag **not** set; `generalError` shown; retry possible | |
| `MainViewModel` | Preferences load | `Loading` → `Ready`; failure → `Ready(SYSTEM, onboardingCompleted = false)` | |
| `ReportsViewModel` | Preview totals equal §4.1 for November; export success posts a success snackbar; exporter failure posts an error snackbar | |
| `BackupRestoreViewModel` | Import invalid file → message `error_backup_invalid`; delete-all requires exact `DELETE` | |

---

## 6. Room, repository and migration tests (androidTest, in-memory database)

**Setup:** `TestDatabaseRule` creates `KabanDatabase` in memory and runs `DatabaseCallback` (so defaults are seeded). Fixture rows from §4 are inserted through the repositories.

| Area | Test | Expected |
|---|---|---|
| Seeding (INV-13) | New database | 14 categories (8 expense + 6 income incl. the system one) |
| | Delete all categories, close and reopen the same file | **0** categories (no re-seed) |
| Categories (INV-10) | Insert “food & dining” when “Food & Dining” exists (same kind) | Rejected |
| | Same name in the other kind | Allowed |
| Foreign keys | Delete a category referenced by a transaction | Fails (RESTRICT) |
| | Delete a goal with transactions | Its transactions are deleted (CASCADE) |
| Aggregates | `observeBalanceTotals` for fixture | 1400000 / 236050 / 250000 / 30000 |
| | `observePeriodTotals` Nov | income 900000 (opening excluded), expense 236050, deposits 250000, withdrawals 30000 |
| | `observePeriodTotals` Oct | income 0 |
| | `observeDailyExpenseTotals` Nov | six rows as in §4.1 |
| | `observeExpenseByCategory` Nov | Bills 150000, Food 66050, Transport 20000 in that order |
| | `observeSavedByGoal` | Laptop 170000, Emergency 50000 |
| | `observeExpenseTotal` Nov all / Food | 236050 / 66050 |
| History (F-07) | Month filter Nov | 11 rows; summary count 11 |
| | Type = {EXPENSE} Nov | 6 rows |
| | Category = {Food} + all-time | 3 rows |
| | Query `Lunch` (insert a row with that description) matches case-insensitively | 1 row |
| | Query `%` with only one description containing `%` | 1 row |
| | Query `_` similarly | only rows with a literal underscore |
| | Sort AMOUNT_DESC | first row is 150000 (Bills) |
| | **Count consistency:** for each filter above, `HistorySummary.count` equals the number of items loaded from `observeHistory` (collect all pages) | Equal |
| | 1,500 inserted rows | Count equals loaded items across pages |
| Savings atomicity (INV-06) | Withdraw 200000 from Laptop (saved 170000) | `Failure(Conflict(INSUFFICIENT_SAVED))`; no row inserted |
| | Two parallel withdrawals of 100000 from Laptop | Exactly one succeeds |
| | Delete deposit #7 (200000) while a withdrawal of 30000 exists | `Failure(Conflict(INSUFFICIENT_SAVED))`; rows unchanged |
| | Edit deposit #7 down to 10000 | Rejected (saved would be −20000) |
| | `restore` of a deleted deposit | Same id and values come back |
| Goal delete (INV-14) | Delete Laptop | Its 2 transactions gone; available balance rises by 170000 |
| Category delete (INV-07..09) | In use, no target | `Conflict(CATEGORY_IN_USE)` |
| | With target | Transactions moved; its budgets deleted |
| | System category delete/rename/archive | `Conflict(CATEGORY_PROTECTED)` |
| | Last active expense category archive | `Conflict(LAST_ACTIVE_CATEGORY)` |
| Budgets (INV-11/12) | Second overall MONTHLY budget from 2026-11 | `Conflict(BUDGET_OVERLAP)` |
| | Overall budgets 2026-11 and a CUSTOM budget overlapping | Allowed |
| | `changeMonthlyAmount(overall, 600000, 2026-12)` | Old row ends 2026-11-30; new row starts 2026-12-01 at 600000; Nov progress still uses 500000 |
| | `changeMonthlyAmount` with effective month = start month | Updated in place (one row) |
| | `endMonthly(id, 2026-11)` for a budget starting 2026-11 | Row deleted |
| | `observeProgress(2026-11)` | Overall + Food with the §4.1 numbers |
| Delete all data | `deleteAllData` | All user rows gone; 14 default categories present; preferences untouched |
| Migrations | Open version-1 database from the committed `1.json` | Opens and validates |
| | (from Phase 10) migrate 1 → 2 with data | All rows preserved; `journal_entries` exists; chain test 1 → latest passes |

---

## 7. Navigation tests (androidTest, Compose)

Use `KabanScaffold` + `KabanNavHost` with a `TestNavHostController` and fake screens, forcing layouts with `LocalKabanLayoutOverride`.

| Test | Expected |
|---|---|
| Compact layout | Nodes `nav_home`, `nav_transactions`, `nav_add`, `nav_budgets`, `nav_savings` exist; no rail/sidebar; top bar has `nav_more` icon |
| Medium layout (700 × 900) | Rail exists with `nav_add` at top and `nav_more`; no floating bar |
| Phone landscape (800 × 360) | Rail (not floating bar) |
| Expanded layout (1280 × 800) | Sidebar exists; toggle changes it between collapsed and expanded |
| Click `nav_transactions` | Current destination is `Transactions`; tab highlighted |
| Back from `Transactions` | Destination is `Dashboard`; Back again leaves the activity |
| Tab state | Scroll a list on Budgets, switch to Savings and back → scroll position kept |
| `nav_add` | Navigates to `TransactionEditor` with null `transactionId` |
| Layout change at runtime (Compact → Expanded) | Same destination, chrome replaced, no crash |
| Selected tab for `GoalDetail` | SAVINGS highlighted; for `Settings` MORE highlighted |
| Cross-link | Tapping a donut slice navigates to `Transactions` with the matching arguments |

---

## 8. Compose UI tests (stateless content composables, androidTest)

Test `XContent` composables with fixed state; no Hilt needed.

| Composable | Test | Expected |
|---|---|---|
| `TransactionEditorContent` | Initial create state | Amount field focused; Save visible; “Save & add another” visible; Delete absent |
| | State with `AMOUNT_INVALID_FORMAT` issue | The message `validation_amount_invalid_format` is displayed under the amount field |
| | Savings selected, no goals | Message “Create a savings goal first” displayed |
| `DashboardContent` | State from fixture | Texts `₱9,439.50`, `₱9,000.00`, `₱2,360.50`, `₱2,200.00` present |
| | Compact vs Expanded | Compact: single column (cards stacked); Expanded: side column exists (test tag `dashboard_side_column`) |
| | Balance negative | “Your balance is below zero” shown |
| `BudgetCard` | Over-budget state | Text “Over budget by …” and the alert icon description are present |
| | Meter semantics | `contentDescription` contains percent used, remaining and pace |
| `GoalCard` | Complete goal | “Goal reached” shown |
| `TransactionRow` | Expense / income / deposit | Display `−₱…` / `+₱…` / unsigned with “Deposit”; semantics sentence matches `DESIGN_SYSTEM.md` §10 |
| `TransactionsContent` | Empty (no data) / empty (filters) | “No transactions yet” + Add / “No matches” + Clear filters |
| States | `EmptyState`, `ErrorState` | Action button invokes callback |
| Font scale | Editor and dashboard at 2.0 font scale | All buttons reachable (scrolling allowed); no clipped Save button |

---

## 9. Offline tests

### 9.1 Automated
* **Manifest check:** after `./gradlew :app:processReleaseMainManifest`, the merged manifest (found under `app/build/intermediates/merged_manifests/release/`) must **not** contain `android.permission.INTERNET`. Task P11-T05 adds this check to `verifyRules` or a documented command.
* **No network code:** `verifyRules` fails if `java.net.` , `okhttp`, `retrofit`, `firebase` or `HttpURLConnection` appears in `app/src/main`.

### 9.2 Manual offline script (record results in `docs/PROGRESS.md`)
With **airplane mode ON** and Wi-Fi off, on a fresh install:
1. Complete onboarding with an opening balance of 5000.
2. Add an expense, an income, a savings deposit (after creating a goal) and a withdrawal.
3. Edit and delete a transaction; Undo the deletion.
4. Create an overall and a category budget; confirm meters update.
5. Search and filter in History.
6. Export PDF, Excel and CSV to local storage.
7. Export a JSON backup, delete all data, import the backup, confirm balances are identical.
8. Kill the app mid-edit; reopen and confirm no corruption.
**Expected:** every step works; no error mentions the network.

---

## 10. Export validation

| Artefact | Test | Type | Expected |
|---|---|---|---|
| CSV | Generate for fixture November | JVM | BOM present; CRLF; header `Date,Type,Category,Goal,Description,Note,Amount`; 11 data rows; amounts like `250.50` |
| | Description `a, "b"` + newline | JVM | Field quoted; inner quotes doubled; parses back identically |
| | Description `=1+1` | JVM | Written as `'=1+1` |
| XLSX | Unzip output | JVM | Contains `[Content_Types].xml`, `_rels/.rels`, `xl/workbook.xml`, `xl/_rels/workbook.xml.rels`, `xl/styles.xml`, three `xl/worksheets/sheetN.xml` |
| | Parse every XML part with a standard XML parser | JVM | All well-formed |
| | Sheet “Transactions” amounts | JVM | Numeric cells (`t` attribute absent or `n`), values equal major units; sum of expense rows = 2360.50 |
| | Date cells | JVM | Numeric serial with a date style (`yyyy-mm-dd`) |
| | Sheet names | JVM | `Summary`, `By category`, `Transactions` |
| | Opens without repair prompt | Manual | Excel, LibreOffice Calc, Google Sheets — tick each in `PROGRESS.md` |
| PDF | Generate for fixture | androidTest | File exists; `PdfRenderer` opens it; page count ≥ 1; page 1 bitmap is not all-white |
| | 200-row range | androidTest | Page count ≥ 2 |
| Report model | `BuildReportUseCase` for November | JVM (fakes) | totals 900000 / 236050 / deposits 250000 / withdrawals 30000; rows 11; categories Bills, Food, Transport |
| Consistency | Report totals vs Dashboard totals for the same range | JVM (fakes) | Identical |
| Scale | 10,000-row export | androidTest or manual | Completes; UI stays responsive; no `OutOfMemoryError` |

---

## 11. Backup tests

| Test | Expected |
|---|---|
| Serialize fixture → parse | Equal to the original data (round trip) |
| Replace-all import into a non-empty database | Database equals the file |
| Merge: same id, newer `updatedAt` in file | File row wins; older in file → local row kept; missing ids added |
| Corrupt JSON, missing field | `Conflict(BACKUP_INVALID)`; no change |
| `backupSchemaVersion = 99` | `Conflict(BACKUP_UNSUPPORTED_VERSION)`; no change |
| Transaction referencing an unknown category | `BACKUP_INVALID`; no change |
| Savings withdrawal exceeding deposits in the file | `BACKUP_INVALID` (INV-06) |
| Future-dated row | `BACKUP_INVALID` |
| Failure injected mid-import | Whole import rolled back (database unchanged) |
| `MERGE` with a file whose `currencyCode` differs from the local currency | `BACKUP_INVALID`; no change |

---

## 12. Performance and manual checks

### 12.1 Performance
Seed 10,000 rows (and 50,000 for the export) with the **debug-only** `DebugDataSeeder` (task P11-T06). During a 10-second fling of the History list and while the Dashboard recomputes, `adb shell dumpsys gfxinfo com.aetherbyte.kaban` must show **under 5% janky frames**. Dashboard first content within 1 second on a mid-range device or emulator.

### 12.2 Accessibility (record in `PROGRESS.md`)
1. TalkBack: complete add-transaction and view a budget; every control is announced meaningfully; transaction rows read as full sentences.
2. System font scale 200%: Dashboard, editor, History remain usable.
3. Accessibility Scanner: no touch-target or contrast findings on Dashboard, editor, Budgets.
4. Animations off: no meter animation, no shimmer.

### 12.3 Adaptive matrix (record in `PROGRESS.md`)
Check Dashboard, Transactions, an editor and Budgets on: 360 × 640 dp phone; 412 × 915 dp phone; phone landscape (915 × 412); 800 × 1280 tablet portrait; 1280 × 800 tablet landscape; the resizable emulator dragged across 600 and 840 dp. Expected chrome and layouts per `DESIGN_SYSTEM.md` §11.

---

## 13. Feature → test traceability

| Feature | Acceptance criteria | Main tests |
|---|---|---|
| F-00 | AC-00-1…7 | §3.6, §7 |
| F-01 | AC-01-1…5 | §5 (Onboarding), §3.1 |
| F-02 | AC-02-1…7 | §3.5, §4.1, §5, §6, §8 |
| F-03 | AC-03-1…9 | §3.1, §3.3, §5, §6, §8 |
| F-04 | AC-04-1…7 | §6 (seeding, categories) |
| F-05 | AC-05-1…8 | §3.5, §6 (budgets), §8 |
| F-06 | AC-06-1…6 | §3.5, §6 (savings), §8 |
| F-07 | AC-07-1…9 | §5, §6 (history), §12.1 |
| F-08 | AC-08-1…6 | §10 |
| F-09 | AC-09-1…4 | §7, §8 |
| F-10 | AC-10-1…5 | §11, §9.1 |
| F-11 | AC-11-1…3 | §6 (migration) |
| F-12 | AC-12-1…3 | §9, `verifyRules` |
