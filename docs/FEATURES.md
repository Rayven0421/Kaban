# FEATURES.md — Kaban Feature Specifications

**Status:** Source of truth for what each feature does. Acceptance criteria (`AC-…`) are referenced by `TASKS.md` and `TESTING.md`.
**Related:** `DATABASE.md` (rules `INV-xx`, formulas `CALC-xx`, repository methods), `ARCHITECTURE.md` (class names), `DESIGN_SYSTEM.md` (components), `NAVIGATION.md` (routes).

**Legend:** **MVP** = required. **SHOULD** = built after the MVP is complete, only if time allows (each has its own optional task). **POST-MVP** = documented, not scheduled.

| Id | Feature | Scope |
|---|---|---|
| F-00 | App shell and adaptive navigation | MVP |
| F-01 | Onboarding | MVP |
| F-02 | Dashboard | MVP |
| F-03 | Transactions: create, edit, delete (income, expense, savings) | MVP |
| F-04 | Categories | MVP |
| F-05 | Budgets | MVP (custom periods: SHOULD) |
| F-06 | Savings goals | MVP |
| F-07 | History, search and filtering | MVP (date-range and amount filters: SHOULD) |
| F-08 | Reports and export (PDF, Excel, CSV) | MVP |
| F-09 | More, Settings, About | MVP |
| F-10 | Backup, restore, delete all data | MVP |
| F-11 | Finance Journal | **Optional — postponed** (Phase 10) |
| F-12 | Cross-cutting: offline, errors, loading, empty states, accessibility | MVP |

POST-MVP (not scheduled): biometric lock, recurring transactions, reminders and budget notifications, budget cycle start day, trend chart, share-sheet integration, home-screen widget, Filipino localisation, Firebase sign-in and cloud backup, record-level sync.

---

## F-00 App shell and adaptive navigation

* **Purpose:** a single, adaptive frame around every screen.
* **User behaviour:** the user sees a floating bottom bar on phones, a rail on landscape phones and small tablets, and a collapsible sidebar on large windows. Rotating or resizing keeps their place.
* **UI requirements:** `DESIGN_SYSTEM.md` §11.3; routes in `NAVIGATION.md`.
* **Business rules:** no login gate; Add action is global; theme from `UserPreferences.themeMode`.
* **Data requirements:** `UserPreferences` (theme, onboarding flag).
* **ViewModel (`MainViewModel`):** collects `PreferencesRepository.preferences` and emits `MainUiState.Loading` then `Ready(themeMode, onboardingCompleted)`.
* **Repositories:** `PreferencesRepository`.
* **Validation / errors:** if preferences fail to load, fall back to defaults (`SYSTEM`, onboarding **not** completed) and log the error; the app must still start.
* **Acceptance criteria**
  * AC-00-1: Compact width shows the floating bar with five slots (Home, Transactions, Add, Budgets, Savings) and a ⋯ icon in the top bar that opens More.
  * AC-00-2: Width 600–839 dp, or landscape phone, shows the rail with Add on top and More at the bottom.
  * AC-00-3: Width ≥ 840 dp (height not compact) shows the sidebar; its toggle switches 80 ↔ 240 dp.
  * AC-00-4: Changing window size at runtime keeps the current destination and scroll position.
  * AC-00-5: Switching tabs preserves each tab's state; Back from a non-Home tab goes to Home, then exits.
  * AC-00-6: The theme setting (System/Light/Dark) applies immediately and persists after restart.
  * AC-00-7: A splash screen shows until preferences are loaded; there is no flash of the wrong theme.

---

## F-01 Onboarding

* **Purpose:** collect the minimum setup and start the user with a correct balance.
* **User behaviour:** on first launch, the user picks a currency (default PHP), optionally enters a starting balance, and taps **Get started**. A **Skip** option keeps defaults and no opening balance.
* **UI requirements:** single full-screen page (centred column, max 560 dp): logo mark, title, currency dropdown (`SupportedCurrencies`), optional `MoneyField` “How much money do you have right now?”, `KabanPrimaryButton` “Get started”, `KabanTextButton` “Skip”.
* **Business rules:** INV-15 (currency fixed afterwards). A starting balance > 0 is saved as an **INCOME** transaction dated today in the system category “Opening balance” (id `cat_income_opening`) with description “Opening balance”. Zero or empty creates nothing. The flag `onboarding_completed` is set **only after** everything succeeded.
* **Data requirements:** `PreferencesRepository.setCurrency`, `TransactionRepository.add`.
* **ViewModel (`OnboardingViewModel`, `OnboardingUiState`):** holds selected currency and amount text; on **Get started** parses the amount with `MoneyParser` (empty allowed), calls `setCurrency`, then (if amount > 0) `TransactionRepository.add(...)`, then `setOnboardingCompleted()`. Any failure shows `generalError` and leaves the flag false.
* **Validation:** amount text must parse (MoneyParser rules in F-03) and be ≥ 0; blank is allowed.
* **Error handling:** failure shows a banner with the mapped message; the user can retry.
* **Acceptance criteria**
  * AC-01-1: First launch shows onboarding; second launch (after finishing) goes straight to the Dashboard.
  * AC-01-2: Entering 5000 with PHP creates one INCOME row of 500000 minor units in “Opening balance” dated today, and the Dashboard shows an available balance of ₱5,000.00.
  * AC-01-3: Leaving the amount blank or tapping Skip creates no transaction.
  * AC-01-4: Invalid amount (for example `1e5`) shows an error and does not complete onboarding.
  * AC-01-5: Selecting JPY makes the amount field reject decimals.

---

## F-02 Dashboard

* **Purpose:** answer “What do I have left, and am I on track?” at a glance.
* **User behaviour:** the user sees a greeting, their available balance, this month's income/expense/savings, budget progress, charts and the latest transactions; they can step to previous months; tapping items navigates to details.
* **UI requirements:** layouts per width in `DESIGN_SYSTEM.md` §11.4. Content, top to bottom on Compact:
  1. `KabanTopBar` with greeting text (“Good morning” for hours 5–11, “Good afternoon” 12–17, otherwise “Good evening”, from the injected `Clock`) and the ⋯ icon.
  2. `MonthStepper` (current month by default; “next” disabled at the current month).
  3. `BalanceHeroCard`: available balance (CALC-05, **all time, not month-scoped**), line “Total funds ₱X · ₱Y in savings”. If balance < 0: amount in `error` colour and the text “Your balance is below zero”.
  4. `SummaryCard`s: **Income** (CALC-01 for the selected month), **Expense** (CALC-02), **Savings** (CALC-04 net savings for the month).
  5. `BudgetOverviewCard`: overall budget `BudgetMeter` + “₱X left of ₱Y” + (current month only) “Safe to spend ₱Z per day” (CALC-18); up to 3 category budgets as compact meters (highest `fractionUsed` first). With no budgets: text “Set a monthly budget to track your spending” and a button to `Budgets`.
  6. `InsightRow` chip: “₱X more/less than last month” (only when last month's expense > 0). The safe-to-spend figure is shown **only** inside the budget card (item 5), never duplicated as a chip.
  7. `SpendingBarChartCard`: `BarChart` of daily expenses for the selected month.
  8. `CategoryDonutCard`: `DonutChart` of expenses by category for the selected month (empty message if none).
  9. `RecentTransactionsCard`: the 5 latest transactions (all time, newest by date then creation time) using `TransactionRow`; “View all” → `Transactions`.
* **Business rules:** CALC-01…07, CALC-13…18. Savings never counted as expense. Opening balance excluded from monthly income but included in available balance.
* **Data requirements:** all via `ObserveDashboardUseCase(month)` → `DashboardSummary`.
* **ViewModel (`DashboardViewModel`, `DashboardUiState`):** holds `selectedMonth: StateFlow<YearMonth>` (in `SavedStateHandle`); `uiState = selectedMonth.flatMapLatest { observeDashboard(it) }` mapped to `UiState<DashboardSummary>` plus greeting. Functions: `onPreviousMonth()`, `onNextMonth()`, `retry()`.
* **Repositories:** through the use case only.
* **Validation:** none.
* **Error handling:** a failing flow shows `ErrorState` with Retry; individual cards never crash the screen.
* **Loading / empty:** skeletons matching the layout; with zero transactions and zero budgets show the whole dashboard with zeros plus an `EmptyState`-style prompt “Add your first transaction” in the recent card.
* **Acceptance criteria**
  * AC-02-1: With the `TESTING.md` §4 fixture and today = 2026-11-20, the Dashboard shows Available balance ₱9,439.50, Income ₱9,000.00, Expense ₱2,360.50, Savings ₱2,200.00 (net savings this month), total in savings ₱2,200.00.
  * AC-02-2: The same data shows overall budget ₱2,360.50 of ₱5,000.00 (47%), ₱2,639.50 left, safe to spend ₱239.95 per day.
  * AC-02-3: Adding, editing or deleting a transaction updates the Dashboard without any manual refresh.
  * AC-02-4: Stepping to October shows October's figures (Income ₱0.00, Expense ₱0.00) while the balance hero is unchanged.
  * AC-02-5: Empty database shows zeros and the add prompt, with no crash.
  * AC-02-6: Layouts match `DESIGN_SYSTEM.md` §11.4 at Compact, Medium and Expanded widths.
  * AC-02-7: Charts expose content descriptions; the donut legend lists every slice.

---

## F-03 Transactions: create, edit, delete

* **Purpose:** record every money movement: income, expense, savings deposit, savings withdrawal.
* **User behaviour:** the user taps Add (or a row to edit), picks a type, enters an amount, picks a category (or a savings goal), a date, and optional description and note, then saves. They can delete from a list (swipe or menu) or from the editor, with Undo.
* **UI requirements:** `TransactionEditorScreen` inside `EditorContainer`, field order:
  1. `SegmentedTypeSelector` (Expense | Income | Savings). Selecting **Savings** reveals a second two-option control (Deposit | Withdrawal).
  2. `MoneyField` (focused on open in create mode).
  3. For Income/Expense: `CategoryPicker` of active categories of the matching kind (the system “Opening balance” category is hidden unless the row being edited already uses it). For Savings: goal chips (non-archived goals). If there are no goals: message “Create a savings goal first” and a button opening `GoalEditor`.
  4. For Savings withdrawal: helper text “Saved in this goal: ₱X”.
  5. `DateField` (default today, no future dates).
  6. `KabanTextField` “Description” (counter 200).
  7. `KabanTextField` “Note (optional)” (multi-line, counter 1000).
  8. Footer: `KabanPrimaryButton` “Save”; in create mode also `KabanSecondaryButton` “Save & add another” and a chip “N added”; in edit mode a `KabanDestructiveButton`-styled text “Delete”.
* **Money input rules (`MoneyParser`, in this order):**
  1. Trim. Empty → `AMOUNT_REQUIRED`.
  2. Remove thousands commas (`,`). The remainder must contain only digits and at most one `.` and at least one digit; otherwise `AMOUNT_INVALID_FORMAT` (rejects `1e5`, `-5`, `+5`, spaces, `1.2.3`, letters). `.5` and `5.` are accepted.
  3. More digits after the `.` than `currency.fractionDigits` → `AMOUNT_TOO_MANY_DECIMALS` (strict: `10.500` is rejected for PHP; any `.` with digits is rejected for JPY).
  4. Value is zero → `AMOUNT_NOT_POSITIVE`.
  5. Value > `ValidationLimits.maxAmountMinor(currency)` → `AMOUNT_TOO_LARGE`.
  6. Result: `Long` minor units via `BigDecimal` (never `Double`).
* **Business rules:** INV-01…06, INV-16. Changing the type in the editor clears the selected category (if kinds differ) or goal; switching Deposit↔Withdrawal keeps the goal. Description optional; display fallbacks in `DESIGN_SYSTEM.md` §8.5. Deleting or editing a SAVINGS_DEPOSIT that would make a goal's saved amount negative is rejected with `Conflict(INSUFFICIENT_SAVED)`.
* **Data requirements:** `TransactionRepository` (`add`, `update`, `delete`, `restore`, `getById`), `CategoryRepository.observeByKind`, `SavingsRepository.observeGoals(false)`, `PreferencesRepository` (currency).
* **ViewModel (`TransactionEditorViewModel`, `TransactionEditorUiState`, `TransactionFormState`):**
  * Loads the existing row when `transactionId` is set (`getById`); `NotFound` → error state.
  * Form fields as `String`/ids; `onTypeChange`, `onAmountChange`, `onCategorySelect`, `onGoalSelect`, `onDateChange`, `onDescriptionChange`, `onNoteChange`.
  * `onSave(addAnother: Boolean)`: parse amount → build `TransactionInput` → `TransactionValidator.validate` → if issues, show them and stop → `add`/`update` → on success pop (or reset the form when `addAnother`) → on failure show `generalError`.
  * `onDelete()` (edit mode): `delete(id)` → success: post `SnackbarMessage("Transaction deleted", "Undo") { restore(deleted) }` via `SnackbarController`, then pop.
  * Tracks `addedCount` for the “N added” chip; exposes `hasUnsavedChanges` for the discard confirmation.
  * Drafts survive process death through `SavedStateHandle`.
* **Validation:** `TransactionValidator` (INV-01…05) plus the parser above. Field errors appear under the field using `ValidationIssue.field`.
* **Error handling:** `Storage`/`Unknown` → banner “Couldn't save. Please try again.”; the sheet stays open and the entered data stays.
* **Acceptance criteria**
  * AC-03-1: Each of the four types can be created, edited and deleted, and persists after killing the app.
  * AC-03-2: Invalid input shows the matching message under the matching field and saves nothing.
  * AC-03-3: `1e5`, `0.005`, `0`, `-5`, `10000000.01` are rejected with `AMOUNT_INVALID_FORMAT`, `AMOUNT_TOO_MANY_DECIMALS`, `AMOUNT_NOT_POSITIVE`, `AMOUNT_INVALID_FORMAT`, `AMOUNT_TOO_LARGE` respectively; `1,250.50` saves 125050.
  * AC-03-4: “Save & add another” keeps the editor open, clears amount/description/note, keeps type/date/category, and increments the counter.
  * AC-03-5: A date in the future cannot be picked and is rejected by the validator if forced.
  * AC-03-6: Deleting shows “Transaction deleted” with Undo; Undo restores the identical row (same id and values).
  * AC-03-7: A withdrawal larger than the goal's saved amount is rejected and nothing changes.
  * AC-03-8: A simulated repository failure shows the banner and does not close the editor.
  * AC-03-9: Rotating the device or resizing the window keeps the typed values.

---

## F-04 Categories

* **Purpose:** organise income and expenses and let users manage their own categories.
* **User behaviour:** the user opens More → Categories, sees two tabs (Expenses | Income), adds/edits categories, archives or deletes them.
* **UI requirements:** `CategoriesScreen`: `KabanTopBar` (back), tabs per kind, list rows (icon circle, name, “Archived” label if archived, lock icon for the system category), an Add button. `CategoryEditorScreen` (in `EditorContainer`): name field (counter 40), colour grid of the 10 palette colours, icon grid of the 24 icon keys, Save. Delete flow dialogs described below.
* **Business rules:** INV-07…10, INV-13. Kind cannot be changed after creation. Archive hides a category from pickers; history still shows it. **Delete flow:** call `getUsage(id)`. If both counts are 0 → `ConfirmDialog` then `delete(id, null)`. Otherwise show a dialog: “N transactions use this category. Move them to:” with a dropdown of other **active** categories of the same kind; if `budgetCount > 0` add “M budgets for this category will be deleted”; buttons **Move and delete**, **Archive instead**, Cancel.
* **Data requirements:** `CategoryRepository`.
* **ViewModels:** `CategoriesViewModel` (`UiState<CategoriesUiState>` with lists per kind, `selectedKind`; actions `onSelectKind`, `onArchive`, `onUnarchive`, `onDeleteRequested`, `onDeleteConfirmed(id, reassignToId)`); `CategoryEditorViewModel` (form: name, colour, icon; loads by `categoryId`; `onSave`).
* **Validation:** `CategoryValidator` (name 1–40 after trim → `NAME_REQUIRED`/`NAME_TOO_LONG`); duplicate → `NAME_DUPLICATE` from the repository.
* **Error handling:** conflicts mapped to messages (`error_category_protected`, `error_last_active_category`, `error_category_in_use`); shown as snackbars on the list and banners in the editor.
* **Acceptance criteria**
  * AC-04-1: The 8 default expense and 5 visible default income categories exist on first launch; the “Opening balance” category is shown with a lock and has no actions.
  * AC-04-2: Creating “Pets” (EXPENSE) makes it appear in the editor's category picker.
  * AC-04-3: A duplicate name (any case) in the same kind is rejected.
  * AC-04-4: Deleting a category in use requires choosing a target; afterwards its transactions show the target category and its budgets are gone.
  * AC-04-5: The last active category of a kind cannot be archived or deleted.
  * AC-04-6: Deleting every category and restarting the app does **not** re-create the defaults.
  * AC-04-7: Archived categories disappear from the editor picker but their old transactions still display correctly.

---

## F-05 Budgets

* **Purpose:** set spending limits and see progress and pace.
* **User behaviour:** the user views budgets for a month, adds an overall monthly budget and per-category monthly budgets, changes amounts, ends or deletes them.
* **UI requirements:** `BudgetsScreen`: `KabanTopBar`, `MonthStepper`, then the overall budget card (or a “Set overall budget” card), then category budget cards sorted by `fractionUsed` descending (grid per width, `DESIGN_SYSTEM.md` §11.4), and an Add button. `BudgetCard`: icon + name (“Overall” or category), `BudgetMeter` with pace tick, “₱spent of ₱amount”, status line (“On pace”, “Ahead of pace”, “Near limit”, “Over budget by ₱X”, “Under pace”) with icon, and “₱remaining left”. Tapping the “spent” text → `Transactions` filtered (NAVIGATION cross-links). `BudgetEditorScreen` (in `EditorContainer`): create: scope selector (Overall | Category chips of active expense categories), amount field, informational line “Applies every month from <month>”. Edit: amount field, “Apply from” month stepper (not earlier than the budget's start month, default the viewed month), buttons Save, text “End budget from <month>”, destructive “Delete budget” (confirm). **SHOULD:** a Monthly | Custom period segmented control with two `DateField`s for custom budgets.
* **Business rules:** CALC-13…19; INV-11, INV-12; savings never counted; `changeMonthlyAmount` and `endMonthly` semantics in `DATABASE.md` §9.3 (past months keep their old limit). Warning indicators at ≥ 80% and > 100%.
* **Data requirements:** `BudgetRepository`, `CategoryRepository.observeByKind(EXPENSE, false)`.
* **ViewModels:** `BudgetsViewModel` (`selectedMonth`, `UiState<BudgetsUiState>` from `observeProgress(month)`; `onPreviousMonth/onNextMonth`, `retry`); `BudgetEditorViewModel` (loads by `budgetId`; form; `onSave`, `onEndBudget`, `onDelete`).
* **Validation:** `BudgetValidator` (amount rules, custom period rules); overlap → `Conflict(BUDGET_OVERLAP)`.
* **Error handling:** messages per `ARCHITECTURE.md` §4.4; editor stays open on failure.
* **Acceptance criteria**
  * AC-05-1: With the fixture, the Overall card shows ₱2,360.50 of ₱5,000.00, 47%, “Under pace”; the Food card shows ₱660.50 of ₱1,000.00, 66%, “On pace”.
  * AC-05-2: Expenses move the meters; savings deposits/withdrawals never do.
  * AC-05-3: Creating a second overall monthly budget for an overlapping month is rejected with “budget overlap”.
  * AC-05-4: Changing the amount from November onward leaves October still reporting the old limit.
  * AC-05-5: Ending a budget from a month stops it applying from that month; ending it from its first month deletes it.
  * AC-05-6: Deleting a budget removes it from all months after confirmation.
  * AC-05-7: Spending above the limit shows the over-budget state (coral, icon, text “Over budget by ₱X”); 80–100% shows the warning state.
  * AC-05-8 (SHOULD): A custom budget for 2026-12-01..2026-12-07 counts only expenses inside that range.

---

## F-06 Savings goals

* **Purpose:** track money set aside for goals, kept separate from spending.
* **User behaviour:** the user creates goals (name, target, optional date), deposits to and withdraws from them, sees progress, archives or deletes them.
* **UI requirements:** `SavingsScreen`: top bar, “Show archived” chip, `GoalCard` grid (`GoalCard`: icon circle in goal colour, name, `BudgetMeter` in `savings` colour without pace tick, “₱saved of ₱target · N%”, target date and “Save about ₱X per month” when available, check icon + “Goal reached” when complete). Add goal button. `GoalDetailScreen`: back top bar with Edit / Archive-Unarchive / Delete actions; large progress block; stat tiles (Saved, Remaining, Target date, Suggested monthly); buttons **Deposit** and **Withdraw** (Withdraw disabled when saved = 0) opening `TransactionEditor(type = SAVINGS_DEPOSIT or SAVINGS_WITHDRAWAL, goalId)`; list of the goal's contribution rows (`TransactionRow`, tap to edit). `GoalEditorScreen` (in `EditorContainer`): name, target amount, optional target date, optional description (200), colour, icon.
* **Business rules:** CALC-08…12; INV-06, INV-14. Archiving does not move money. Delete confirmation text: “This removes N contribution records and returns ₱X to your available balance.” Goal names may repeat.
* **Data requirements:** `SavingsRepository`, `TransactionRepository.observeByGoal`.
* **ViewModels:** `SavingsViewModel` (`UiState<SavingsUiState>`, `showArchived`); `GoalDetailViewModel` (observes `observeGoal(id)` and `observeByGoal(id)`; `onArchive/onUnarchive/onDelete`); `GoalEditorViewModel` (form; `onSave`).
* **Validation:** `GoalValidator`: name 1–60, target > 0 and ≤ max, target date (if set) after today (`TARGET_DATE_NOT_FUTURE`), description ≤ 200.
* **Error handling:** as in `ARCHITECTURE.md` §4.
* **Acceptance criteria**
  * AC-06-1: With the fixture, “Laptop” shows ₱1,700.00 of ₱40,000.00 (4%), suggested monthly ₱5,471.43 (target date 2027-06-30); “Emergency fund” shows ₱500.00 of ₱10,000.00 (5%).
  * AC-06-2: A deposit lowers the available balance by the deposit and changes no expense or budget figure; a withdrawal raises the balance.
  * AC-06-3: A withdrawal above the saved amount is rejected atomically; two rapid taps never overdraw.
  * AC-06-4: Deleting a goal removes its transactions and the balance rises by the saved amount.
  * AC-06-5: The meter is correct at 0%, 50%, exactly 100% and above 100% (shows “Goal reached”).
  * AC-06-6: Archived goals are hidden unless “Show archived” is on, and their money still counts in total savings.

---

## F-07 History, search and filtering

* **Purpose:** find any transaction quickly and trust the totals.
* **User behaviour:** the user opens Transactions, browses by month or all time, searches, filters by type and categories, sorts, and taps a row to view or edit.
* **UI requirements:** per `DESIGN_SYSTEM.md` §11.4. Elements: search field (350 ms debounce), filter chips (Type: All/Income/Expense/Savings; Categories: opens a multi-select sheet/panel; Month: `MonthStepper` with an “All time” toggle chip), sort menu (Newest, Oldest, Highest amount, Lowest amount), a **summary header** (“N transactions · Income ₱X · Expense ₱Y” from `observeHistorySummary`), the list grouped by day with `DayHeader`s (`HistoryListItem`), swipe-to-delete on Compact, two-pane with `TransactionDetailPane` on Expanded. **SHOULD:** custom date-range and amount-range filters in the filter panel.
* **Business rules:** the list and the summary header use the **same** `TransactionFilter` and the same SQL WHERE (`DATABASE.md` §8.3). Default filter: current month, newest first. Search matches description and note, case-insensitively, treating `%` and `_` literally. Savings rows are included in the list but excluded from the summary's income/expense figures. Delete → Undo as in F-03.
* **Data requirements:** `TransactionRepository.observeHistory`, `observeHistorySummary`, `delete`, `restore`; `CategoryRepository.observeAll(true)` for the filter.
* **ViewModel (`TransactionsViewModel`, `TransactionsUiState`, `HistoryFilterState`):** holds `HistoryFilterState` (types, categoryIds, `month: YearMonth?` (null = all time), query, sort) in `SavedStateHandle`; applies `initialType/initialCategoryId/initialMonth` route arguments once; builds `TransactionFilter` (month → `PeriodResolver.monthRange`); `items = filterFlow.debounce(query only).flatMapLatest { observeHistory(it) }.map { insertSeparators → HistoryListItem }.cachedIn(viewModelScope)`; `summary` from `observeHistorySummary`. Functions: `onQueryChange`, `onTypeToggle`, `onCategoryToggle`, `onMonthChange`, `onAllTimeToggle`, `onSortChange`, `onClearFilters`, `onDelete(id)`, `onSelect(id)` (Expanded detail pane).
* **Validation:** none (SHOULD: min ≤ max for amount range).
* **Error handling:** paging load errors show an inline retry row; summary errors hide the header with a retry.
* **Empty states:** no transactions at all → “No transactions yet” + Add button; filters yielding nothing → “No matches” + **Clear filters**.
* **Acceptance criteria**
  * AC-07-1: With the fixture and month = 2026-11, the list shows 11 rows (the opening balance is October) and the summary reads 11 transactions · Income ₱9,000.00 · Expense ₱2,360.50.
  * AC-07-2: The header count always equals the number of rows in the list, including with more than 1,000 rows.
  * AC-07-3: Searching `%` or `_` matches only descriptions containing those characters.
  * AC-07-4: Filter combinations (type × categories × month × search) return exactly the expected rows.
  * AC-07-5: Clear filters resets every control and shows all rows for the default month.
  * AC-07-6: Filter state survives rotation and process death.
  * AC-07-7: With 10,000 seeded rows, scrolling stays smooth (no visible jank).
  * AC-07-8: On Expanded width, selecting a row fills the detail pane; Edit opens the editor; Delete shows Undo.
  * AC-07-9 (SHOULD): Custom date-range and amount-range filters apply correctly.

---

## F-08 Reports and export

* **Purpose:** produce shareable, date-based financial reports as PDF, Excel or CSV.
* **User behaviour:** the user picks a range (This month, Last month, Custom), sees a preview, and exports. The system file picker asks where to save. A snackbar confirms.
* **UI requirements:** `ReportsScreen`: range chips; for Custom two `DateField`s (start ≤ end ≤ today); preview card (Income, Expense, Net savings, Net cash flow = income − expense, number of transactions, top 5 expense categories); three buttons: Export PDF, Export Excel, Export CSV, with a progress indicator while exporting; empty-range message “No transactions in this period” (exports disabled).
* **File contents**
  * **PDF** (A4, `PdfDocument`): header “Kaban report”, range, generated date, currency; summary table; category breakdown table (name, amount, % of expenses); transactions table (Date, Type, Category or Goal, Description, Amount) with the header row repeated on every page and “Page x of y” footer; long descriptions truncated with an ellipsis to one line.
  * **Excel** (`.xlsx`): sheets **Summary**, **By category**, **Transactions**. Amount cells are **numeric** (major units, number format `#,##0.00`, or `#,##0` for JPY); date cells are real Excel dates formatted `yyyy-mm-dd`; text cells are inline strings; first row bold; column widths set; header row frozen.
  * **CSV:** UTF-8 **with BOM**, CRLF line endings, columns `Date,Type,Category,Goal,Description,Note,Amount` (amount as positive decimal major units with `.`; the Type column gives the meaning). Fields containing comma, quote or newline are quoted with internal quotes doubled. Text fields starting with `=`, `+`, `-` or `@` are prefixed with a single quote (formula-injection protection).
* **Business rules:** Report totals use the same queries as the Dashboard (`observePeriodTotals`, `observeExpenseByCategory`); opening balance excluded from income. Rows newest first. Export runs off the main thread.
* **Data requirements:** `BuildReportUseCase`, `ReportExporter`.
* **ViewModel (`ReportsViewModel`, `ReportsUiState`):** holds selected preset/dates; builds the `Report` for the preview via `BuildReportUseCase`; `onExport(format, out: OutputStream)` calls `ReportExporter.export` and closes the stream; emits success/failure via `SnackbarController`. The **screen** launches `CreateDocument` (mime types `application/pdf`, `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`, `text/csv`) with suggested names `kaban-report_<start>_to_<end>.<ext>` and opens the `OutputStream` from the returned URI.
* **Validation:** custom range: start ≤ end ≤ today.
* **Error handling:** export failure → snackbar “Couldn't create the file”; partially written output is not reported as success.
* **Acceptance criteria**
  * AC-08-1: For the fixture and range 2026-11-01..2026-11-30, the report totals are Income ₱9,000.00, Expense ₱2,360.50, Net savings ₱2,200.00 and match the Dashboard.
  * AC-08-2: The PDF opens in a PDF viewer, has the sections above, and paginates with repeated headers for a 200-row range.
  * AC-08-3: The XLSX opens without a repair prompt in Excel, LibreOffice and Google Sheets (manual check recorded); amounts are numeric and sum correctly.
  * AC-08-4: The CSV round-trips a description containing a comma, a quote and a newline, and neutralises a description starting with `=`.
  * AC-08-5: A 10,000-row export completes without freezing the UI or running out of memory.
  * AC-08-6: An empty range disables export and shows the message.

---

## F-09 More, Settings and About

* **Purpose:** gather secondary tools and preferences.
* **User behaviour:** More lists Categories, Reports, Backup & Restore, Settings, About (and Journal when enabled). Settings lets the user pick the theme and shows the currency.
* **UI requirements:** `MoreScreen`: list of rows (icon, title, chevron) centred (max 560). `SettingsScreen`: “Appearance” with three radio rows (System default, Light, Dark); “Currency” row showing the code and symbol, read-only, with the note “Set during setup”. `AboutScreen`: app name, version name and code (`BuildConfig`), the statements “Your data stays on this device.” and “Kaban does not use the internet.”, and a licences section listing the bundled fonts (OFL).
* **Business rules:** theme change applies immediately; INV-15.
* **Data requirements:** `PreferencesRepository`.
* **ViewModel (`SettingsViewModel`, `SettingsUiState`):** exposes preferences; `onThemeSelected(mode)`.
* **Validation / errors:** write failure → snackbar; selection reverts to the stored value.
* **Acceptance criteria**
  * AC-09-1: More shows all entries and each navigates correctly.
  * AC-09-2: Choosing Dark or Light changes the theme at once and persists.
  * AC-09-3: Currency is displayed but cannot be edited.
  * AC-09-4: About shows the correct version.

---

## F-10 Backup, restore and delete all data

* **Purpose:** protect the user's data without any account or internet.
* **User behaviour:** the user exports a JSON backup to a location of their choice, imports a backup (replace or merge), or deletes all data.
* **UI requirements:** `BackupRestoreScreen`: three cards. **Export:** “Last backup: <date or Never>”, button “Export backup”. **Import:** button “Import backup” → file picker → dialog “Replace all data” (destructive, confirmation required) or “Merge with existing data”. **Delete all data:** destructive button → dialog requiring the user to type `DELETE`.
* **Business rules:** `DATABASE.md` §13 (format, validation, modes) and INV-13/16. Import is validated in full before any write and is **atomic**. Delete-all removes transactions, budgets, goals and categories, then re-seeds the default categories; preferences are kept. The screen suggests exporting a backup before importing or deleting.
* **Data requirements:** `DataManagementRepository`.
* **ViewModel (`BackupRestoreViewModel`, `BackupRestoreUiState`):** `onExport(out)`, `onImport(input, mode)`, `onDeleteAll()`; state: `isWorking`, last backup time, import summary; failures via `AppError.toUiText()` (`BACKUP_INVALID`, `BACKUP_UNSUPPORTED_VERSION`, `Storage`).
* **Validation:** backup validator rules; typed `DELETE` (exact, case-sensitive).
* **Error handling:** invalid file → “This file is not a valid Kaban backup.”; newer version → “This backup was made by a newer version of Kaban.”; nothing changes on any failure.
* **Acceptance criteria**
  * AC-10-1: Export → delete all data → import (Replace all) restores identical balances and row counts.
  * AC-10-2: Merge keeps the newer `updatedAt` row when ids collide and adds missing rows.
  * AC-10-3: A corrupt file, a file with an invariant violation, and an unsupported-version file are each rejected with the right message and no data change.
  * AC-10-4: Delete all data requires typing `DELETE`, leaves only the default categories, and the app keeps working.
  * AC-10-5: The merged release manifest contains **no** `INTERNET` permission.

---

## F-11 Finance Journal — OPTIONAL, POSTPONED (Phase 10)

Decision (`PROJECT_OVERVIEW.md` §7): the AshNotes block editor is **not** carried over. The MVP's notes support is the optional `note` on each transaction (F-03). The Journal is built only after the MVP is complete **and** the project owner approves it.

* **Purpose:** a small plain-text diary for money reflections.
* **User behaviour:** More → Journal lists entries (newest first) with search; the user creates and edits entries with a title, body (plain text), a date, and an optional link to one savings goal.
* **UI requirements:** `JournalScreen` (search field, list, Add), `JournalEditorScreen` (in `EditorContainer`: title, body, date, goal picker, Save, Delete in edit mode).
* **Business rules:** gated by `FeatureFlags.JOURNAL`; entries live in `journal_entries` (version 2 migration, `DATABASE.md` §12.3); included in the backup file from `backupSchemaVersion = 2`. Finance code must not depend on journal code.
* **Data requirements:** a `JournalRepository` (interface in `domain`, implementation in `data`) — to be specified in full in `DATABASE.md` when the phase is approved.
* **ViewModels:** `JournalViewModel`, `JournalEditorViewModel`.
* **Validation:** title 1–80 characters, body ≤ 5000.
* **Acceptance criteria**
  * AC-11-1: Migration 1 → 2 preserves all existing data (`MigrationTest`).
  * AC-11-2: Setting `FeatureFlags.JOURNAL = false` removes every entry point and the app builds and runs.
  * AC-11-3: Entries can be created, edited, deleted and searched.

---

## F-12 Cross-cutting requirements

| Requirement | Specification |
|---|---|
| Offline | Every MVP feature works with no network. The manifest declares no `INTERNET` permission. No library that needs the network is added |
| Errors | Every write returns `AppResult`; every failure is shown (`ARCHITECTURE.md` §4). No empty `catch` |
| Loading | Skeleton placeholders matching each layout (`DESIGN_SYSTEM.md` §9) |
| Empty states | Every list/data screen has an `EmptyState` with the next action |
| Strings | All user-visible text in `strings.xml` |
| Accessibility | `DESIGN_SYSTEM.md` §10 |
| Responsiveness | `DESIGN_SYSTEM.md` §11 |
| Process death | Filters and drafts restored (`SavedStateHandle`) |
| Time | All "today" and "now" values come from the injected `Clock` |

* **Acceptance criteria**
  * AC-12-1: With airplane mode on, every MVP flow (add, edit, delete, budget, goal, report, backup) works.
  * AC-12-2: A forced storage failure in a fake repository shows a message in every editor (no silent success).
  * AC-12-3: `./gradlew verifyRules` passes (no forbidden patterns).
