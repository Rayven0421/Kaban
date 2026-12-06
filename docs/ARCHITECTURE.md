# ARCHITECTURE.md — Kaban Architecture

**Status:** Source of truth for structure, layering and **all class names**. A task may only create or use classes listed in §5–§7 (or named explicitly in that task).
**Related:** `DATABASE.md` (tables, queries), `DESIGN_SYSTEM.md` (UI components), `NAVIGATION.md` (routes), `FEATURES.md` (behaviour).
**Package root:** `com.aetherbyte.kaban` → `app/src/main/java/com/aetherbyte/kaban/`

---

## 1. Overall architecture

Kaban is a **single-module** (`:app`) native Android app. Code is organised by layer at the core and by feature at the UI.

```mermaid
flowchart TB
    subgraph PRES["Presentation (feature/, navigation/, core/designsystem)"]
        S[Screen composables] --> VM[ViewModels]
    end
    subgraph DOM["Domain (pure Kotlin: no android.* / androidx.*)"]
        UC[Use cases - only 2]
        RI[Repository interfaces]
        CALC[Calculators + Validators]
        MODEL[Models]
    end
    subgraph DATA["Data (data/)"]
        RIMPL[Repository implementations]
        DAO[Room DAOs + KabanDatabase]
        DS[DataStore]
        EXP[Exporters + Backup]
    end
    VM --> UC
    VM --> RI
    UC --> RI
    VM --> CALC
    RIMPL -.implements.-> RI
    RIMPL --> DAO
    RIMPL --> DS
    RIMPL --> CALC
    EXP -.implements.-> RI
```

**Decision:** one module. Multi-module is rejected as unjustified for a solo student project.

### 1.1 Layer responsibilities

| Layer | Package | Contains | Must not |
|---|---|---|---|
| Presentation | `feature/*`, `navigation/`, `core/designsystem/` | Screens, ViewModels, UI state, navigation, design-system components | Import Room, DAOs, DataStore, entities |
| Domain | `domain/` | Models, repository **interfaces**, calculators, validators, money parsing/formatting, 2 use cases | Import `android.*` or `androidx.*` (only `java.*`, `kotlin.*`, `kotlinx.coroutines.flow`, and Paging's `PagingData` type, see note) |
| Data | `data/` | Room, DataStore, repository implementations, mappers, exporters, backup | Contain UI strings or composables |
| Core | `core/common/`, `core/designsystem/` | `AppResult`, `AppError`, `UiText`, `UiState`, theme, components | Contain feature logic |
| DI | `di/` | Hilt modules | Contain logic |

*Note:* `TransactionRepository.observeHistory` returns `Flow<PagingData<TransactionItem>>`. `PagingData` comes from `androidx.paging:paging-common`, which is Android-free. This is the **only** permitted `androidx` import in `domain/`, and `verifyRules` allows `androidx.paging` there.

### 1.2 Dependency rules (enforced by `./gradlew verifyRules`)

1. `domain` imports nothing from `data`, `feature`, `core/designsystem`, or `navigation`.
2. `data` imports `domain` and `core/common` only.
3. `feature/*` imports `domain`, `core/*`, `navigation` types it needs (routes). A feature **never** imports another feature's classes; shared UI lives in `core/designsystem`.
4. No file imports `androidx.room` outside `data/` and `di/`.
5. No `LiveData`, no `GlobalScope`, no `fallbackToDestructiveMigration`, no empty `catch`.

---

## 2. MVVM structure

Every screen follows the same shape:

| Piece | Rule |
|---|---|
| `XScreen` (stateful wrapper) | Gets the ViewModel with `hiltViewModel()`, collects `uiState` with `collectAsStateWithLifecycle()`, passes plain values and lambdas down |
| `XContent` (stateless) | Takes `uiState` and callbacks only. Has `@Preview`s at Compact, Medium, Expanded widths |
| `XViewModel` | `@HiltViewModel`. Exposes **one** `StateFlow<XUiState>` built with `combine(...).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)` (or `MutableStateFlow` for forms). Exposes functions for user actions (`onXxx`). Never holds a `Context` or a composable |
| `XUiState` | An immutable `data class` or a `UiState<T>` (see §4). Contains display-ready data, no Android types |
| One-off effects | Snackbars go through `SnackbarController` (§6). Navigation is performed by the screen from a callback or a `Channel<XEvent>` the screen collects |
| Process-death state | Filter state and form drafts that must survive use `SavedStateHandle` |

**Rule of thumb:** ViewModels call **repositories directly** for plain CRUD. Use cases exist only for the two cases in §7.

---

## 3. Data flow

### 3.1 Read path (reactive, no manual refresh)

```mermaid
sequenceDiagram
    participant UI as Screen
    participant VM as ViewModel
    participant Repo as Repository (interface)
    participant Impl as RepositoryImpl
    participant DAO as Room DAO
    UI->>VM: collectAsStateWithLifecycle()
    VM->>Repo: observeXxx() : Flow
    Repo->>Impl: (Hilt-bound implementation)
    Impl->>DAO: observeXxx() : Flow<Row>
    DAO-->>Impl: emits on every table change
    Impl-->>VM: Flow<DomainModel> (mapped)
    VM-->>UI: StateFlow<UiState>
```

### 3.2 Write path

```mermaid
sequenceDiagram
    participant UI as Editor Screen
    participant VM as EditorViewModel
    participant Val as Validator
    participant Repo as Repository
    participant DB as Room (withTransaction)
    UI->>VM: onSave()
    VM->>Val: validate(input)
    alt issues found
        Val-->>VM: List<ValidationIssue>
        VM-->>UI: show field errors (nothing saved)
    else valid
        VM->>Repo: add(input) / update(id, input)
        Repo->>Val: validate again (defence)
        Repo->>DB: write (+ INV-06 check for savings)
        DB-->>Repo: ok / exception
        Repo-->>VM: AppResult
        alt Failure
            VM-->>UI: error message (UiText) - editor stays open
        else Success
            VM-->>UI: close editor / reset for "Save and add another"
        end
    end
    Note over DB,UI: Room re-emits all observed Flows, so Dashboard, History and Budgets update automatically
```

### 3.3 Calculation placement

| Kind | Where |
|---|---|
| Sums, group-bys | SQL in DAOs (`DATABASE.md` §8). Never load every row into memory to total it |
| Derived numbers (balance, pace, remaining, safe spend, goal progress) | Pure Kotlin in `domain/calc/` |
| Display formatting (money, dates) | `MoneyFormatter` (domain/money) and `core/format/DateFormatter` |

---

## 4. UI state and error handling

### 4.1 `UiState<T>` (list/data screens)

`sealed interface UiState<out T>` with: `Loading`, `Empty`, `Content(data: T)`, `Error(message: UiText)`. A ViewModel emits `Loading` first, `Empty` when there is nothing to show, `Error` when a flow throws (after `.catch`), else `Content`. Every `Error` shows a **Retry** action that re-subscribes (`retry()` function on the ViewModel triggers a new collection via a `MutableStateFlow<Int>` retry counter).

### 4.2 Form state

Editor ViewModels expose a `data class XFormState` (text fields as `String`, selected ids, `issues: List<ValidationIssue>`, `isSaving: Boolean`, `generalError: UiText?`). Field errors are shown under the field; `generalError` as a banner inside the editor.

### 4.3 `AppResult` and `AppError`

* Write methods return `AppResult<T>`: `Success(value)` or `Failure(error: AppError)`.
* `AppError`: `Validation(issues: List<ValidationIssue>)`, `NotFound`, `Conflict(reason: ConflictReason)`, `Storage`, `Unknown`.
* `safeCall { }` (in `core/common/SafeCall.kt`) wraps a suspend block: catches `Exception`, **rethrows `CancellationException`**, maps `SQLiteException`/`IOException` to `Storage` and everything else to `Unknown`, and **logs** the exception with `Log.e`.
* ViewModels map every `Failure` to a user message with `AppError.toUiText()` (`core/common/ErrorMapping.kt`). **Raw exception text is never shown.**
* **No swallowed errors:** no empty `catch`, no `catch` that only logs and continues as if it worked.

### 4.4 Message catalogue

| Condition | String resource key |
|---|---|
| `Storage` | `error_storage` |
| `Unknown` | `error_unknown` |
| `NotFound` | `error_not_found` |
| `Conflict(INSUFFICIENT_SAVED)` | `error_insufficient_saved` |
| `Conflict(CATEGORY_IN_USE)` | `error_category_in_use` |
| `Conflict(CATEGORY_PROTECTED)` | `error_category_protected` |
| `Conflict(LAST_ACTIVE_CATEGORY)` | `error_last_active_category` |
| `Conflict(BUDGET_OVERLAP)` | `error_budget_overlap` |
| `Conflict(BACKUP_INVALID)` | `error_backup_invalid` |
| `Conflict(BACKUP_UNSUPPORTED_VERSION)` | `error_backup_unsupported_version` |
| `ValidationError.X` | `validation_<x lowercase>` (for example `validation_amount_required`) |

---

## 5. Canonical class catalogue — domain (`domain/`)

### 5.1 Enums (`domain/model/`)

| Enum | Constants |
|---|---|
| `TransactionType` | `INCOME`, `EXPENSE`, `SAVINGS_DEPOSIT`, `SAVINGS_WITHDRAWAL` |
| `CategoryKind` | `INCOME`, `EXPENSE` |
| `BudgetPeriodType` | `MONTHLY`, `CUSTOM` |
| `PaceState` | `UNDER_PACE`, `ON_PACE`, `OVER_PACE`, `OVER_BUDGET` |
| `ThemeMode` | `SYSTEM`, `LIGHT`, `DARK` |
| `SortOrder` | `DATE_DESC`, `DATE_ASC`, `AMOUNT_DESC`, `AMOUNT_ASC` |
| `ImportMode` | `REPLACE_ALL`, `MERGE` |
| `ReportFormat` | `PDF`, `XLSX`, `CSV` |
| `ValidationField` | `AMOUNT`, `DATE`, `DESCRIPTION`, `NOTE`, `CATEGORY`, `GOAL`, `NAME`, `TARGET_AMOUNT`, `TARGET_DATE`, `PERIOD` |
| `ValidationError` | `AMOUNT_REQUIRED`, `AMOUNT_INVALID_FORMAT`, `AMOUNT_NOT_POSITIVE`, `AMOUNT_TOO_MANY_DECIMALS`, `AMOUNT_TOO_LARGE`, `DATE_REQUIRED`, `DATE_IN_FUTURE`, `DESCRIPTION_TOO_LONG`, `NOTE_TOO_LONG`, `CATEGORY_REQUIRED`, `CATEGORY_KIND_MISMATCH`, `CATEGORY_NOT_ALLOWED`, `GOAL_REQUIRED`, `GOAL_NOT_ALLOWED`, `NAME_REQUIRED`, `NAME_TOO_LONG`, `NAME_DUPLICATE`, `TARGET_DATE_NOT_FUTURE`, `PERIOD_REQUIRED`, `PERIOD_INVALID` |
| `ConflictReason` | `INSUFFICIENT_SAVED`, `CATEGORY_IN_USE`, `CATEGORY_PROTECTED`, `LAST_ACTIVE_CATEGORY`, `BUDGET_OVERLAP`, `BACKUP_INVALID`, `BACKUP_UNSUPPORTED_VERSION` |

(`AppError`, `AppResult`, `ValidationIssue`, `ConflictReason`, `ValidationField`, `ValidationError` live in `core/common/`; they are pure Kotlin and may be imported by `domain`. The table above lists them together for convenience.)

### 5.2 Data classes (`domain/model/`)

All money fields are `Long` minor units. All dates are `java.time.LocalDate`. Timestamps are `Long` epoch ms.

| Class | Fields |
|---|---|
| `Transaction` | `id`, `type: TransactionType`, `amountMinor`, `occurredOn`, `categoryId?`, `goalId?`, `description`, `note?`, `createdAt`, `updatedAt` |
| `TransactionItem` | `transaction: Transaction`, `categoryName?`, `categoryColorArgb: Int?`, `categoryIconKey?`, `goalName?` (display row) |
| `TransactionInput` | `type`, `amountMinor: Long?`, `date: LocalDate?`, `categoryId?`, `goalId?`, `description: String`, `note: String?` (what editors submit) |
| `Category` | `id`, `name`, `kind`, `colorArgb: Int`, `iconKey`, `systemKey?`, `isArchived`, `sortOrder`, `createdAt`, `updatedAt` |
| `CategoryInput` | `name`, `kind`, `colorArgb`, `iconKey` |
| `CategoryUsage` | `transactionCount: Int`, `budgetCount: Int` |
| `Budget` | `id`, `periodType`, `categoryId?`, `amountMinor`, `startDate`, `endDate?`, `createdAt`, `updatedAt` |
| `BudgetInput` | `periodType`, `categoryId?`, `amountMinor: Long?`, `startDate: LocalDate?`, `endDate: LocalDate?` |
| `BudgetProgress` | `budget`, `categoryName?`, `categoryColorArgb: Int?`, `categoryIconKey?`, `periodRange: DateRange`, `spentMinor`, `remainingMinor`, `fractionUsed: Double`, `elapsedFraction: Double`, `paceState: PaceState` |
| `SavingsGoal` | `id`, `name`, `targetAmountMinor`, `targetDate?`, `description?`, `colorArgb`, `iconKey`, `isArchived`, `createdAt`, `updatedAt` |
| `GoalInput` | `name`, `targetAmountMinor: Long?`, `targetDate: LocalDate?`, `description: String?`, `colorArgb: Int`, `iconKey` |
| `GoalProgress` | `goal`, `savedMinor`, `remainingMinor`, `fraction: Double`, `isComplete: Boolean`, `suggestedMonthlyMinor: Long?` |
| `DateRange` | `start: LocalDate`, `end: LocalDate` (both inclusive) |
| `TypeTotals` | `incomeMinor`, `expenseMinor`, `depositMinor`, `withdrawalMinor`; derived `netSavingsMinor = depositMinor − withdrawalMinor` |
| `DailyTotal` | `date`, `amountMinor` |
| `CategoryTotal` | `categoryId`, `name`, `colorArgb: Int`, `iconKey`, `amountMinor`, `transactionCount: Int` |
| `TransactionFilter` | `types: Set<TransactionType> = {}`, `categoryIds: Set<String> = {}`, `dateRange: DateRange? = null`, `query: String = ""`, `minAmountMinor: Long? = null`, `maxAmountMinor: Long? = null`, `sort: SortOrder = DATE_DESC` |
| `HistorySummary` | `count: Int`, `incomeMinor`, `expenseMinor` |
| `UserPreferences` | `themeMode`, `currencyCode`, `onboardingCompleted`, `lastBackupAtEpochMs: Long?` |
| `DashboardSummary` | `month: YearMonth`, `currencyCode`, `availableBalanceMinor`, `totalSavingsMinor`, `monthTotals: TypeTotals`, `previousMonthExpenseMinor`, `overallBudget: BudgetProgress?`, `topCategoryBudgets: List<BudgetProgress>` (max 3), `safeDailySpendMinor: Long?`, `recent: List<TransactionItem>` (5), `daily: List<DailyTotal>`, `categoryBreakdown: List<CategoryTotal>` |
| `Report` | `range: DateRange`, `currencyCode`, `generatedOn: LocalDate`, `totals: TypeTotals`, `categoryBreakdown: List<CategoryTotal>`, `rows: List<TransactionItem>` |
| `ImportSummary` | `categories: Int`, `transactions: Int`, `budgets: Int`, `goals: Int` (rows inserted or updated) |
| `ValidationIssue` | `field: ValidationField`, `error: ValidationError` |

### 5.3 Money (`domain/money/`)

| Class | Responsibility |
|---|---|
| `CurrencyInfo` | `code`, `symbol`, `fractionDigits` |
| `SupportedCurrencies` | The list: PHP (₱, 2), USD ($, 2), EUR (€, 2), GBP (£, 2), JPY (¥, 0); `byCode(code)`; default PHP |
| `MoneyParser` | `parse(text: String, currency: CurrencyInfo): MoneyParseResult`. Rules in `FEATURES.md` §F-03. `MoneyParseResult` is `Success(amountMinor: Long)` or `Failure(error: ValidationError)` |
| `MoneyFormatter` | `format(amountMinor, currency)` → `₱1,234.50`; `formatSigned(amountMinor, type, currency)` → `+₱1,000.00` / `−₱250.50` (U+2212) / unsigned for savings; `formatCompact(amountMinor, currency)` → `₱1.2K` (rule: let `major` = amount in major units; `major >= 1,000,000` → `major/1,000,000` with at most 1 decimal and suffix `M`; `major >= 1,000` → `major/1,000` with at most 1 decimal and suffix `K`; otherwise the whole number, rounded half-up; a trailing `.0` is dropped; symbol first); `toInputText(amountMinor, currency)` → `1234.50` (for editing). Deterministic: `DecimalFormat` with `DecimalFormatSymbols(Locale.US)`, independent of device locale |

### 5.4 Validation (`domain/validation/`)

| Class | Responsibility |
|---|---|
| `ValidationLimits` | Constants: `MAX_AMOUNT_MAJOR = 10_000_000L`, `DESCRIPTION_MAX = 200`, `NOTE_MAX = 1000`, `CATEGORY_NAME_MAX = 40`, `GOAL_NAME_MAX = 60`, `GOAL_DESCRIPTION_MAX = 200`; `maxAmountMinor(currency)` = `MAX_AMOUNT_MAJOR × 10^fractionDigits`. **The only place these numbers are defined** |
| `TransactionValidator` | `validate(input: TransactionInput, today: LocalDate, currency: CurrencyInfo, categoryKind: CategoryKind?): List<ValidationIssue>` (INV-01..05) |
| `CategoryValidator` | `validate(input: CategoryInput): List<ValidationIssue>` |
| `BudgetValidator` | `validate(input: BudgetInput, currency: CurrencyInfo): List<ValidationIssue>` (INV-01, 02, 12) |
| `GoalValidator` | `validate(input: GoalInput, today: LocalDate, currency: CurrencyInfo): List<ValidationIssue>` |

### 5.5 Calculators (`domain/calc/`)

| Class | Functions |
|---|---|
| `BalanceCalculator` | `availableBalance(allTime: TypeTotals)` (CALC-05), `totalSavings(allTime)` (CALC-06), `totalFunds(allTime)` (CALC-07) |
| `PeriodResolver` | `monthRange(month: YearMonth): DateRange`, `totalDays(range): Int`, `elapsedDays(range, today): Int`, `monthsUntil(today, target): Int` (CALC-12), `previousMonth(month)` |
| `BudgetCalculator` | `progress(budget, categoryName?, categoryColorArgb?, categoryIconKey?, spentMinor, month: YearMonth, today): BudgetProgress` (CALC-13..17, 19); `safeDailySpendMinor(progress, today): Long?` (CALC-18) |
| `GoalCalculator` | `progress(goal, savedMinor, today): GoalProgress` (CALC-08..12) |

### 5.6 Repository interfaces (`domain/repository/`)

`TransactionRepository`, `CategoryRepository`, `BudgetRepository`, `SavingsRepository`, `PreferencesRepository`, `DataManagementRepository`, `ReportExporter` — method lists in `DATABASE.md` §9.

### 5.7 Use cases (`domain/usecase/`)

| Class | Responsibility |
|---|---|
| `ObserveDashboardUseCase` | `operator invoke(month: YearMonth): Flow<DashboardSummary>`. Combines `TransactionRepository` (`observeBalanceTotals`, `observePeriodTotals` for the month and the previous month, `observeDailyExpenseTotals`, `observeExpenseByCategory`, `observeRecent(5)`), `BudgetRepository.observeProgress(month)` and `PreferencesRepository`. Computes `availableBalanceMinor`/`totalSavingsMinor` with `BalanceCalculator`, `topCategoryBudgets` (category budgets sorted by `fractionUsed` descending, first 3) and `safeDailySpendMinor` (only when `month` is the current month and an overall budget exists) |
| `BuildReportUseCase` | `suspend operator invoke(range: DateRange): Report`. Uses `TransactionRepository.observePeriodTotals(range).first()`, `observeExpenseByCategory(range).first()`, `getInRange(range)` and `PreferencesRepository` for the currency; `generatedOn` from `Clock` |

No other use cases exist. Do not add more without updating this file.

---

## 6. Canonical class catalogue — core (`core/`)

| Class / file | Package | Responsibility |
|---|---|---|
| `AppResult`, `AppError`, `ValidationIssue`, `ConflictReason` | `core/common` | §4.3 |
| `SafeCall.kt` | `core/common` | `safeCall` helper |
| `UiText` | `core/common` | `Resource(@StringRes id, args)` or `Plain(text)`; composable `asString()` extension lives in `core/designsystem/UiTextExt.kt` |
| `UiState` | `core/common` | §4.1 |
| `ErrorMapping.kt` | `core/common` | `AppError.toUiText()`, `ValidationIssue.toUiText()` |
| `FeatureFlags` | `core/common` | `object` with `const val JOURNAL = false` |
| `SnackbarController`, `SnackbarMessage` | `core/common` | `@Singleton`. `SnackbarMessage(text: UiText, actionLabel: UiText? = null, onAction: (suspend () -> Unit)? = null)`. Exposes `val messages: Flow<SnackbarMessage>` (backed by a `Channel`) and `fun show(message)`. Collected once by `KabanScaffold` |
| `DateFormatter` | `core/format` | `formatDay(date)` (`Tue, 5 Nov`), `formatMonth(yearMonth)` (`November 2026`), `formatFull(date)` (`5 Nov 2026`); deterministic `Locale.ENGLISH` |
| `IoDispatcher`, `DefaultDispatcher` | `core/common` | `@Qualifier` annotations |

Design-system classes are catalogued in `DESIGN_SYSTEM.md` §12 (single list). Navigation classes are in `NAVIGATION.md` §2.

---

## 7. Canonical class catalogue — data (`data/`)

| Area | Classes |
|---|---|
| Database | `KabanDatabase`, `Converters`, `DatabaseCallback`, `DefaultCategories` (`data/local/`) |
| Entities | `CategoryEntity`, `TransactionEntity`, `BudgetEntity`, `SavingsGoalEntity` (`data/local/entity/`) |
| DAOs | `CategoryDao`, `TransactionDao`, `BudgetDao`, `SavingsGoalDao` (`data/local/dao/`) |
| Projections | `TypeTotalsRow`, `DailyTotalRow`, `CategoryTotalRow`, `GoalSavedRow`, `HistorySummaryRow`, `CategoryUsageRow`, `TransactionItemRow` (`data/local/projection/`) |
| Mappers | `CategoryMappers.kt`, `TransactionMappers.kt`, `BudgetMappers.kt`, `GoalMappers.kt` (`data/mapper/`) |
| Preferences | `PreferencesDataSource` (`data/preferences/`) |
| Repositories | `TransactionRepositoryImpl`, `CategoryRepositoryImpl`, `BudgetRepositoryImpl`, `SavingsRepositoryImpl`, `PreferencesRepositoryImpl`, `DataManagementRepositoryImpl` (`data/repository/`) |
| Export | `ReportExporterImpl`, `PdfReportWriter`, `XlsxReportWriter`, `CsvReportWriter`, `ReportLabels` (English constants used **inside exported files**: type names, sheet names, column headers; this is file content, not UI text) (`data/export/`) |
| Backup | `BackupModels.kt` (`BackupDocument`, `BackupCategory`, `BackupTransaction`, `BackupBudget`, `BackupSavingsGoal`), `BackupSerializer`, `BackupValidator` (`data/backup/`) |
| DI | `AppModule` (provides `Clock`, dispatchers), `DatabaseModule` (database, DAOs), `PreferencesModule` (DataStore), `RepositoryModule` (`@Binds` for every repository interface and `ReportExporter`) (`di/`) |

**Dependencies of repository implementations** (constructor-injected): `TransactionRepositoryImpl(database: KabanDatabase, transactionDao, categoryDao, goalDao, preferences: PreferencesRepository, validator: TransactionValidator, clock: Clock)`; `CategoryRepositoryImpl(database, categoryDao, validator: CategoryValidator, clock)`; `BudgetRepositoryImpl(database, budgetDao, transactionDao, categoryDao, validator: BudgetValidator, calculator: BudgetCalculator, preferences, clock)`; `SavingsRepositoryImpl(database, goalDao, transactionDao, validator: GoalValidator, calculator: GoalCalculator, preferences, clock)`; `PreferencesRepositoryImpl(dataSource: PreferencesDataSource)`; `DataManagementRepositoryImpl(database, all four DAOs, serializer, validator: BackupValidator, preferences, clock, @ApplicationContext context)`. Validators and calculators are plain classes with `@Inject constructor()` so Hilt can construct them.

---

## 8. Presentation catalogue (`feature/`)

| Feature folder | Screen | ViewModel | UI state / form state | Feature-only components |
|---|---|---|---|---|
| `onboarding` | `OnboardingScreen` | `OnboardingViewModel` | `OnboardingUiState` | — |
| `dashboard` | `DashboardScreen` | `DashboardViewModel` | `DashboardUiState` | `BalanceHeroCard`, `RecentTransactionsCard`, `SpendingBarChartCard`, `CategoryDonutCard`, `BudgetOverviewCard`, `InsightRow` |
| `transactions` | `TransactionsScreen` | `TransactionsViewModel` | `TransactionsUiState`, `HistoryFilterState` | `FilterPanel`, `TransactionDetailPane`, `HistoryListItem` (sealed: `DayHeaderItem(date)`, `RowItem(item)`) |
| `transactions/editor` | `TransactionEditorScreen` | `TransactionEditorViewModel` | `TransactionEditorUiState` (contains `TransactionFormState`) | — |
| `budgets` | `BudgetsScreen` | `BudgetsViewModel` | `BudgetsUiState` | `BudgetCard` |
| `budgets/editor` | `BudgetEditorScreen` | `BudgetEditorViewModel` | `BudgetEditorUiState` | — |
| `savings` | `SavingsScreen` | `SavingsViewModel` | `SavingsUiState` | `GoalCard` |
| `savings/detail` | `GoalDetailScreen` | `GoalDetailViewModel` | `GoalDetailUiState` | — |
| `savings/editor` | `GoalEditorScreen` | `GoalEditorViewModel` | `GoalEditorUiState` | — |
| `categories` | `CategoriesScreen` | `CategoriesViewModel` | `CategoriesUiState` | — |
| `categories/editor` | `CategoryEditorScreen` | `CategoryEditorViewModel` | `CategoryEditorUiState` | — |
| `reports` | `ReportsScreen` | `ReportsViewModel` | `ReportsUiState` | — |
| `settings` | `SettingsScreen`, `AboutScreen` | `SettingsViewModel` | `SettingsUiState` | — |
| `backup` | `BackupRestoreScreen` | `BackupRestoreViewModel` | `BackupRestoreUiState` | — |
| `more` | `MoreScreen` | — (stateless) | — | — |
| `main` (root) | — | `MainViewModel` | `MainUiState` (`Loading`, `Ready(themeMode, onboardingCompleted)`) | — |
| `journal` *(optional, Phase 10)* | `JournalScreen`, `JournalEditorScreen` | `JournalViewModel`, `JournalEditorViewModel` | `JournalUiState`, `JournalEditorUiState` | — |

---

## 9. Dependency injection

* Hilt only. `KabanApp` is `@HiltAndroidApp`; `MainActivity` is `@AndroidEntryPoint`.
* Modules are `@InstallIn(SingletonComponent::class)`.
* `RepositoryModule` binds **interface → implementation** with `@Binds`. ViewModels depend on **interfaces only**.
* `AppModule` provides `Clock` as `Clock.systemDefaultZone()`. **Never call `LocalDate.now()` or `System.currentTimeMillis()` directly** in domain or data code; use the injected `Clock` so tests can fix time.
* Tests replace `Clock` and use fakes from `app/src/test/java/com/kaban/app/fakes/`.

---

## 10. Concurrency

* All suspend repository functions are main-safe (Room's suspend DAOs are; exporters and backup switch to `@IoDispatcher`).
* ViewModels use `viewModelScope`. No `GlobalScope`.
* Flows from Room are cold and re-emit on table changes; ViewModels never poll.

---

## 11. Applying the architecture consistently — checklist for every feature

1. Domain types and validators exist (and have unit tests) before UI.
2. Repository interface method exists in `DATABASE.md` §9 before use.
3. ViewModel depends on interfaces, exposes one `StateFlow`, maps `AppResult` failures to `UiText`.
4. Screen = stateful wrapper + stateless content + previews at three widths.
5. All strings in `strings.xml`; all colours from the theme; all dimensions from `KabanSpacing`/`KabanShapes`.
6. No class is created that is not in this catalogue unless the task names it.
7. `./gradlew verifyRules test lint` passes.

---

## 12. Architectural decisions recorded here

| Id | Decision | Reason |
|---|---|---|
| AD-1 | Single module | Solo developer, no build-time benefit from modules |
| AD-2 | Only two use cases | Plain CRUD goes ViewModel → repository; avoids documentation drift seen in AshNotes |
| AD-3 | Savings movements share the `transactions` table | One ledger for history, search, paging and export |
| AD-4 | Editors are `dialog` navigation destinations; full-screen on compact widths, centred card on larger widths (not a bottom sheet) | Simplest reliable way to get Back, process-death restore and one code path |
| AD-5 | `SnackbarController` singleton for snackbars | Lets any ViewModel post an undo message even after its screen has closed |
| AD-6 | Offline-only MVP; no INTERNET permission; no Firebase in the build | Offline-first requirement; cloud is a post-MVP option (`ROADMAP.md`) |
| AD-7 | Custom Canvas charts | Three simple charts; no dependency |
| AD-8 | In-house XLSX writer behind `ReportExporter` | Apache POI is unsuitable on Android; see `IMPLEMENTATION_PLAN.md` §6 |
