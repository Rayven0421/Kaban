# DATABASE.md — Kaban Room Database Specification

**Status:** Source of truth for all persistence. If code and this file disagree, stop and ask (see `AGENTS.md`).
**Related:** `ARCHITECTURE.md` (layers, class catalogue), `FEATURES.md` (rules per feature), `TESTING.md` (fixtures).
**Package root:** `com.aetherbyte.kaban` — database code lives in `data/local/`.

---

## 1. Conventions (apply to every table)

| Topic | Rule |
|---|---|
| Database | Room. File name `kaban.db`. Class `KabanDatabase`. Version **1** at launch. `exportSchema = true`; schema JSON is written to `app/schemas/` and **committed**. |
| Primary keys | `TEXT`. User-created rows use `UUID.randomUUID().toString()`. Seeded default categories use the fixed ids in §10. |
| Timestamps | `created_at` and `updated_at` are `INTEGER` epoch **milliseconds, UTC**, on every table. Set from the injected `Clock`. |
| Dates | A transaction date is a **local calendar date** stored as ISO `TEXT` (`yyyy-MM-dd`) through `Converters`. Never store a time of day for a transaction date. ISO text sorts and compares correctly with `BETWEEN`. |
| Money | `INTEGER` (Kotlin `Long`) in **minor units** (centavos). Always **positive**; the transaction `type` gives the sign. Never `Double`/`Float`/`REAL` for money. |
| Enums | Stored by name (Room's native enum support). **Never rename an enum constant** after release; it would corrupt stored data. |
| Booleans | `INTEGER` 0/1. |
| Foreign keys | Declared with explicit `onDelete`. Room enforces them. |
| Deletes | **Hard deletes.** Undo is done by re-inserting the same row (same id). No soft-delete columns in version 1. |
| Destructive migration | **Forbidden.** Never call `fallbackToDestructiveMigration`. |
| Derived values | Never stored (see §5). |

---

## 2. Entity-relationship diagram

```mermaid
erDiagram
    categories ||--o{ transactions : "category_id (RESTRICT)"
    savings_goals ||--o{ transactions : "goal_id (CASCADE)"
    categories ||--o{ budgets : "category_id (RESTRICT)"

    categories {
        TEXT id PK
        TEXT name
        TEXT kind
        INTEGER color_argb
        TEXT icon_key
        TEXT system_key
        INTEGER is_archived
        INTEGER sort_order
        INTEGER created_at
        INTEGER updated_at
    }
    transactions {
        TEXT id PK
        TEXT type
        INTEGER amount_minor
        TEXT occurred_on
        TEXT category_id FK
        TEXT goal_id FK
        TEXT description
        TEXT note
        INTEGER created_at
        INTEGER updated_at
    }
    budgets {
        TEXT id PK
        TEXT period_type
        TEXT category_id FK
        INTEGER amount_minor
        TEXT start_date
        TEXT end_date
        INTEGER created_at
        INTEGER updated_at
    }
    savings_goals {
        TEXT id PK
        TEXT name
        INTEGER target_amount_minor
        TEXT target_date
        TEXT description
        INTEGER color_argb
        TEXT icon_key
        INTEGER is_archived
        INTEGER created_at
        INTEGER updated_at
    }
```

User preferences are **not** in Room (see §11). `journal_entries` is added only in version 2 and only if Phase 10 is approved (see §12.3).

---

## 3. Tables and entities

### 3.1 `categories` — entity `CategoryEntity`

| Column | Type | Null | Notes |
|---|---|---|---|
| `id` | TEXT | no | PK |
| `name` | TEXT | no | 1–40 characters after trimming |
| `kind` | TEXT (enum `CategoryKind`) | no | `INCOME` or `EXPENSE`. Immutable after creation |
| `color_argb` | INTEGER | no | One of the 10 palette colours (see `DESIGN_SYSTEM.md` §3.5), stored as signed ARGB Int |
| `icon_key` | TEXT | no | One of the icon keys in §3.5. Never a drawable id |
| `system_key` | TEXT | yes | `OPENING_BALANCE` for the one system category; otherwise null |
| `is_archived` | INTEGER | no | Default 0. Archived categories are hidden from pickers but history keeps working |
| `sort_order` | INTEGER | no | Ascending. New categories get `max(sort_order) + 1` |
| `created_at`, `updated_at` | INTEGER | no | |

Indexes: `UNIQUE (kind, name COLLATE NOCASE)` named `idx_categories_kind_name`; `UNIQUE (system_key)` named `idx_categories_system_key` (SQLite allows many NULLs in a unique index).

### 3.2 `transactions` — entity `TransactionEntity`

| Column | Type | Null | Notes |
|---|---|---|---|
| `id` | TEXT | no | PK |
| `type` | TEXT (enum `TransactionType`) | no | `INCOME`, `EXPENSE`, `SAVINGS_DEPOSIT`, `SAVINGS_WITHDRAWAL` |
| `amount_minor` | INTEGER | no | `> 0` |
| `occurred_on` | TEXT | no | ISO date, **not after today** |
| `category_id` | TEXT | yes | FK → `categories.id` `ON DELETE RESTRICT`. Required for INCOME/EXPENSE, must be null for SAVINGS_* |
| `goal_id` | TEXT | yes | FK → `savings_goals.id` `ON DELETE CASCADE`. Required for SAVINGS_*, must be null for INCOME/EXPENSE |
| `description` | TEXT | no | 0–200 characters. May be empty (UI shows the category name or "Savings deposit/withdrawal" as fallback) |
| `note` | TEXT | yes | 0–1000 characters |
| `created_at`, `updated_at` | INTEGER | no | |

Indexes: `idx_transactions_occurred_on (occurred_on)`; `idx_transactions_type_date (type, occurred_on)`; `idx_transactions_category (category_id)`; `idx_transactions_goal (goal_id)`.

### 3.3 `budgets` — entity `BudgetEntity`

| Column | Type | Null | Notes |
|---|---|---|---|
| `id` | TEXT | no | PK |
| `period_type` | TEXT (enum `BudgetPeriodType`) | no | `MONTHLY` or `CUSTOM` |
| `category_id` | TEXT | yes | FK → `categories.id` `ON DELETE RESTRICT`. Null = the **overall** budget |
| `amount_minor` | INTEGER | no | `> 0` |
| `start_date` | TEXT | no | MONTHLY: first day of its first month. CUSTOM: first day (inclusive) |
| `end_date` | TEXT | yes | MONTHLY: last day of its final month, or null while ongoing. CUSTOM: required, inclusive, `>= start_date` |
| `created_at`, `updated_at` | INTEGER | no | |

Indexes: `idx_budgets_category (category_id)`; `idx_budgets_dates (start_date, end_date)`.

A budget has **no archive flag**. Its lifecycle is: create → change amount (versioned) → end (sets `end_date`) → delete. This avoids a dead column.

### 3.4 `savings_goals` — entity `SavingsGoalEntity`

| Column | Type | Null | Notes |
|---|---|---|---|
| `id` | TEXT | no | PK |
| `name` | TEXT | no | 1–60 characters after trimming |
| `target_amount_minor` | INTEGER | no | `> 0` |
| `target_date` | TEXT | yes | Optional deadline, must be after today when set or changed |
| `description` | TEXT | yes | Up to 200 characters |
| `color_argb` | INTEGER | no | Palette colour |
| `icon_key` | TEXT | no | Icon key from §3.5 |
| `is_archived` | INTEGER | no | Default 0. Archived goals keep their saved money counted as savings |
| `created_at`, `updated_at` | INTEGER | no | |

Index: `idx_goals_archived (is_archived)`.

### 3.5 Icon keys (`icon_key` values)

Allowed keys (the UI maps each to a Material icon in `CategoryIcon`; unknown keys fall back to `category`):
`restaurant`, `directions_bus`, `receipt`, `shopping_bag`, `health`, `movie`, `school`, `category`, `work`, `wallet`, `store`, `card_giftcard`, `account_balance`, `savings`, `home`, `flight`, `pets`, `phone`, `coffee`, `fitness`, `laptop`, `car`, `gift`, `star`.

### 3.6 Entity classes ↔ domain models

Mappers are extension functions in `data/mapper/`: `CategoryMappers.kt`, `TransactionMappers.kt`, `BudgetMappers.kt`, `GoalMappers.kt` (`toDomain()` / `toEntity()`). Entities never leave `data`.

---

## 4. Type converters (`Converters` in `data/local/`)

| Converter | Behaviour |
|---|---|
| `LocalDate` → `String` | `date.toString()` (ISO-8601, `yyyy-MM-dd`) |
| `String` → `LocalDate` | `LocalDate.parse(text)` |

Enums need no converter. Nullable `LocalDate` handled by the same pair.

---

## 5. Stored vs calculated

| Value | Stored? | Where it comes from |
|---|---|---|
| Transaction amount, type, date, category, goal | **Stored** | `transactions` |
| Budget limit and period | **Stored** | `budgets` |
| Goal target | **Stored** | `savings_goals` |
| Currency, theme, onboarding flag | **Stored** | DataStore preferences |
| Income / expense / savings totals for a period | Calculated | `TransactionDao` aggregates (§8) |
| Available balance, total savings, total funds | Calculated | `BalanceCalculator` from all-time `TypeTotals` |
| Budget spent, remaining, percent, pace | Calculated | `BudgetCalculator` |
| Goal saved amount, progress, completion | Calculated | `GoalCalculator` + `observeSavedByGoal` |
| Safe daily spend, suggested monthly saving | Calculated | `BudgetCalculator`, `GoalCalculator` |
| Category usage counts | Calculated | `CategoryDao.usageCounts` |

---

## 6. Calculation definitions (each has an id used by tests)

Let `T(type, range)` be the sum of `amount_minor` for rows of that `type` in the inclusive date range. All results are `Long` minor units unless stated.

| Id | Figure | Definition |
|---|---|---|
| CALC-01 | Period income | `T(INCOME, range)` **excluding** rows whose category has `system_key = 'OPENING_BALANCE'` |
| CALC-02 | Period expense | `T(EXPENSE, range)` |
| CALC-03 | Period deposits / withdrawals | `T(SAVINGS_DEPOSIT, range)` / `T(SAVINGS_WITHDRAWAL, range)` |
| CALC-04 | Period net savings | deposits − withdrawals |
| CALC-05 | **Available balance** (all time) | all-time `INCOME` (**including** opening balance) − `EXPENSE` − `SAVINGS_DEPOSIT` + `SAVINGS_WITHDRAWAL` |
| CALC-06 | Total savings | all-time deposits − withdrawals |
| CALC-07 | Total funds | CALC-05 + CALC-06 (equals all-time income − expense) |
| CALC-08 | Goal saved | deposits − withdrawals where `goal_id` = the goal (archived goals included) |
| CALC-09 | Goal fraction | `saved / target` as `Double` (display ratio only); may exceed 1.0 |
| CALC-10 | Goal remaining | `max(0, target − saved)` |
| CALC-11 | Goal complete | `saved >= target` |
| CALC-12 | Suggested monthly saving | Only when `target_date` set and goal not complete: `monthsLeft = max(1, (targetYear*12 + targetMonth) − (todayYear*12 + todayMonth))`; result = `ceil(remaining / monthsLeft)` using integer arithmetic. Otherwise null |
| CALC-13 | Budget spent | `T(EXPENSE, budgetRange)` filtered to the budget's category when `category_id` is not null (savings never count) |
| CALC-14 | Budget remaining | `amount − spent` (may be negative) |
| CALC-15 | Budget fraction used | `spent / amount` as `Double` |
| CALC-16 | Budget elapsed fraction | `elapsedDays / totalDays`, where `totalDays` = days in the budget range (inclusive) for this month or custom period, and `elapsedDays` = days from range start to **today inclusive**, clamped to `[0, totalDays]` |
| CALC-17 | Pace state | `OVER_BUDGET` if `spent > amount`; else `OVER_PACE` if `fractionUsed > elapsed + 0.05`; else `UNDER_PACE` if `fractionUsed < elapsed − 0.05`; else `ON_PACE`. Warning indicators: fractionUsed ≥ 0.80 → "near limit"; ≥ 1.00 → "over" |
| CALC-18 | Safe daily spend | Overall monthly budget for the current month only: `floor(max(0, remaining) / daysLeft)` where `daysLeft = totalDays − elapsedDays + 1`, minimum 1. Floor division |
| CALC-19 | Budget range for a month | For MONTHLY: the calendar month being viewed (budget must cover it). For CUSTOM: `start_date..end_date` |

Worked numbers for a fixture are in `TESTING.md` §4.

---

## 7. Data integrity rules (each has an id used by tests)

| Id | Rule | Enforced by |
|---|---|---|
| INV-01 | `amount_minor > 0` for transactions, budgets, goal targets | Validators + repository re-check |
| INV-02 | Amount ≤ `10,000,000` major units (×10^fractionDigits minor units) | `ValidationLimits` + validators |
| INV-03 | INCOME/EXPENSE rows have a `category_id` whose `kind` matches the type and a null `goal_id` | `TransactionValidator`, repository, backup validator |
| INV-04 | SAVINGS_* rows have a `goal_id` and a null `category_id` | same |
| INV-05 | `occurred_on` ≤ today (clock) | Validator |
| INV-06 | A goal's saved amount never drops below 0. Every add, update, delete or restore of a SAVINGS_* row runs inside `database.withTransaction`, recalculates saved for each affected goal (old and new) and, if any is negative, aborts with `Conflict(INSUFFICIENT_SAVED)` | `TransactionRepositoryImpl` |
| INV-07 | A category with transactions or budgets cannot be deleted without a reassignment target; deleting with reassignment moves its transactions and **deletes its budgets** (the UI says so first) | `CategoryRepositoryImpl` |
| INV-08 | The system category (`system_key` not null) cannot be renamed, archived, or deleted | `CategoryRepositoryImpl` |
| INV-09 | Each kind keeps at least one non-archived category | `CategoryRepositoryImpl` |
| INV-10 | Category names are unique per kind, case-insensitive (archived included) | Unique index + `CategoryRepositoryImpl` |
| INV-11 | At most one MONTHLY budget per category (or overall when category is null) covers any month. CUSTOM budgets may overlap anything | `BudgetRepositoryImpl` overlap query (§8.4) |
| INV-12 | CUSTOM budgets: `end_date >= start_date`, both required | `BudgetValidator` |
| INV-13 | Default categories are seeded **once**, at database creation, and by `deleteAllData`. They are never re-seeded because the table is empty | `DatabaseCallback`, `DataManagementRepositoryImpl` |
| INV-14 | Goal deletion cascades to its transactions (money returns to the available balance); the UI must confirm and state the amount | FK `CASCADE` + UI |
| INV-15 | Currency cannot change after onboarding (only the onboarding screen writes it) | UI design |
| INV-16 | Any multi-row write is atomic (`withTransaction`) | Repositories |

---

## 8. DAO responsibilities and queries

DAOs live in `data/local/dao/`. DAOs expose `Flow` for reads that the UI observes and `suspend` for writes. DAOs return entities or projection rows, never domain models.

### 8.1 `CategoryDao`

| Method | Purpose |
|---|---|
| `observeAll(): Flow<List<CategoryEntity>>` | All categories ordered by `kind, sort_order, name`; repository filters archived |
| `getById(id)`, `getBySystemKey(key)` | Single lookups |
| `insert(entity)`, `update(entity)`, `deleteById(id)` | Writes |
| `countByName(kind, name, excludeId): Int` | Case-insensitive duplicate check (`COLLATE NOCASE`) |
| `countActiveByKind(kind): Int` | For INV-09 |
| `maxSortOrder(): Int?` | For new rows |
| `usageCounts(id): CategoryUsageRow` | `transactionCount` and `budgetCount` |
| `reassignTransactions(fromId, toId, updatedAt)` | Update `category_id` |
| `deleteBudgetsForCategory(id)` | For INV-07 |
| `insertAll(list)`, `deleteAll()`, `getAll()` | Seeding, backup, delete-all |

### 8.2 `TransactionDao`

Projection classes are in `data/local/projection/`.

| Method | Returns | Purpose |
|---|---|---|
| `insert`, `update`, `deleteById`, `getById` | entity | CRUD |
| `observeRecent(limit)` | `Flow<List<TransactionItemRow>>` | Dashboard recent list |
| `observeBalanceTotals()` | `Flow<TypeTotalsRow>` | CALC-05..07 inputs (all time, opening balance included) |
| `observePeriodTotals(start, end)` | `Flow<TypeTotalsRow>` | CALC-01..04 inputs (opening balance excluded from income) |
| `observeDailyExpenseTotals(start, end)` | `Flow<List<DailyTotalRow>>` | Bar chart |
| `observeExpenseByCategory(start, end)` | `Flow<List<CategoryTotalRow>>` | Donut, reports |
| `observeExpenseTotal(start, end, categoryId)` | `Flow<Long>` | Budget spent |
| `observeSavedByGoal()` | `Flow<List<GoalSavedRow>>` | Goal progress |
| `savedForGoal(goalId)` | `Long` | Inside-transaction check for INV-06 |
| `observeByGoal(goalId)` | `Flow<List<TransactionItemRow>>` | Goal history |
| `pagingSource(...)` | `PagingSource<Int, TransactionItemRow>` | History (see §8.3) |
| `observeHistorySummary(...)` | `Flow<HistorySummaryRow>` | History header |
| `getInRange(start, end)` | `List<TransactionItemRow>` | Reports |
| `getAll()`, `insertAll(list)`, `deleteAll()` | entities | Backup, delete-all |
| `hasAny()` | `Boolean` | Informational |

**Shared joined projection `TransactionItemRow`:**

```sql
SELECT t.*, c.name AS categoryName, c.color_argb AS categoryColorArgb,
       c.icon_key AS categoryIconKey, g.name AS goalName
FROM transactions t
LEFT JOIN categories c ON c.id = t.category_id
LEFT JOIN savings_goals g ON g.id = t.goal_id
```
The row class has `@Embedded val transaction: TransactionEntity` plus the four joined columns.

**Totals (all time):**

```sql
SELECT
  COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount_minor END), 0) AS incomeMinor,
  COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount_minor END), 0) AS expenseMinor,
  COALESCE(SUM(CASE WHEN type = 'SAVINGS_DEPOSIT' THEN amount_minor END), 0) AS depositMinor,
  COALESCE(SUM(CASE WHEN type = 'SAVINGS_WITHDRAWAL' THEN amount_minor END), 0) AS withdrawalMinor
FROM transactions
```

**Totals (period; opening balance excluded from income):**

```sql
SELECT
  COALESCE(SUM(CASE WHEN t.type = 'INCOME'
        AND (c.system_key IS NULL OR c.system_key <> 'OPENING_BALANCE')
        THEN t.amount_minor END), 0) AS incomeMinor,
  COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount_minor END), 0) AS expenseMinor,
  COALESCE(SUM(CASE WHEN t.type = 'SAVINGS_DEPOSIT' THEN t.amount_minor END), 0) AS depositMinor,
  COALESCE(SUM(CASE WHEN t.type = 'SAVINGS_WITHDRAWAL' THEN t.amount_minor END), 0) AS withdrawalMinor
FROM transactions t
LEFT JOIN categories c ON c.id = t.category_id
WHERE t.occurred_on BETWEEN :start AND :end
```

**Daily expense totals:**

```sql
SELECT occurred_on AS date, SUM(amount_minor) AS amountMinor
FROM transactions
WHERE type = 'EXPENSE' AND occurred_on BETWEEN :start AND :end
GROUP BY occurred_on ORDER BY occurred_on
```

**Expense by category:**

```sql
SELECT c.id AS categoryId, c.name AS name, c.color_argb AS colorArgb, c.icon_key AS iconKey,
       SUM(t.amount_minor) AS amountMinor, COUNT(*) AS transactionCount
FROM transactions t JOIN categories c ON c.id = t.category_id
WHERE t.type = 'EXPENSE' AND t.occurred_on BETWEEN :start AND :end
GROUP BY c.id ORDER BY amountMinor DESC
```

**Saved by goal:**

```sql
SELECT goal_id AS goalId,
       SUM(CASE WHEN type = 'SAVINGS_DEPOSIT' THEN amount_minor ELSE -amount_minor END) AS savedMinor
FROM transactions WHERE goal_id IS NOT NULL GROUP BY goal_id
```

**Expense total for a budget:**

```sql
SELECT COALESCE(SUM(amount_minor), 0) FROM transactions
WHERE type = 'EXPENSE' AND occurred_on BETWEEN :start AND :end
  AND (:categoryId IS NULL OR category_id = :categoryId)
```

### 8.3 History filter query (single source for list **and** summary)

Parameters: `typesEmpty: Int`, `types: List<TransactionType>`, `categoriesEmpty: Int`, `categoryIds: List<String>`, `hasRange: Int`, `start: String`, `end: String`, `query: String` (**already LIKE-escaped by the repository**), `minAmount: Long?`, `maxAmount: Long?`, `sort: Int`.

```sql
WHERE (:typesEmpty = 1 OR t.type IN (:types))
  AND (:categoriesEmpty = 1 OR t.category_id IN (:categoryIds))
  AND (:hasRange = 0 OR t.occurred_on BETWEEN :start AND :end)
  AND (:query = '' OR t.description LIKE '%' || :query || '%' ESCAPE '\'
       OR t.note LIKE '%' || :query || '%' ESCAPE '\')
  AND (:minAmount IS NULL OR t.amount_minor >= :minAmount)
  AND (:maxAmount IS NULL OR t.amount_minor <= :maxAmount)
```

Paging query appends (sort codes: 0 = DATE_DESC, 1 = DATE_ASC, 2 = AMOUNT_DESC, 3 = AMOUNT_ASC):

```sql
ORDER BY
  CASE WHEN :sort = 0 THEN t.occurred_on END DESC,
  CASE WHEN :sort = 1 THEN t.occurred_on END ASC,
  CASE WHEN :sort = 2 THEN t.amount_minor END DESC,
  CASE WHEN :sort = 3 THEN t.amount_minor END ASC,
  t.created_at DESC, t.id ASC
```

Summary query uses the **identical WHERE clause**:

```sql
SELECT COUNT(*) AS count,
  COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount_minor END), 0) AS incomeMinor,
  COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount_minor END), 0) AS expenseMinor
FROM transactions t WHERE <same WHERE clause>
```

Notes for the implementer:
- In a Kotlin `@Query` string, write the escape character as `ESCAPE '\\'` (the backslash must be doubled in the Kotlin string).
- `TransactionRepositoryImpl` escapes the user's text before calling the DAO: replace `\` with `\\`, `%` with `\%`, `_` with `\_`, and trim.
- A test must assert that `HistorySummary.count` equals the number of rows the pager would load (`TESTING.md` §6).

### 8.4 `BudgetDao`

| Method | Purpose |
|---|---|
| `observeCovering(monthStart, monthEnd)` | Budgets that overlap the month: `start_date <= :monthEnd AND (end_date IS NULL OR end_date >= :monthStart)` |
| `getById(id)`, `insert`, `update`, `deleteById` | CRUD |
| `countMonthlyOverlap(categoryId, newStart, newEnd, excludeId): Int` | INV-11: `period_type = 'MONTHLY' AND (category_id IS :categoryId) AND start_date <= COALESCE(:newEnd, '9999-12-31') AND (end_date IS NULL OR end_date >= :newStart) AND id <> :excludeId` |
| `insertAll`, `deleteAll`, `getAll` | Backup, delete-all |

### 8.5 `SavingsGoalDao`

| Method | Purpose |
|---|---|
| `observeAll(): Flow<List<SavingsGoalEntity>>` | Ordered by `is_archived, created_at` |
| `observeById(id)`, `getById(id)` | Detail and editor |
| `insert`, `update`, `deleteById` | CRUD |
| `countByName(name, excludeId)` | Duplicate-name warning (case-insensitive); duplicates are **allowed**, so this is informational only and not used for blocking |
| `insertAll`, `deleteAll`, `getAll` | Backup, delete-all |

---

## 9. Repository contracts

Interfaces are in `domain/repository/`. Implementations are in `data/repository/`. **Write methods return `AppResult`**; read methods return `Flow` or `suspend` values. Domain types are defined in `ARCHITECTURE.md` §5.

### 9.1 `TransactionRepository`

| Method | Behaviour |
|---|---|
| `observeRecent(limit): Flow<List<TransactionItem>>` | Newest first by `occurred_on DESC, created_at DESC` |
| `getById(id): Transaction?` | For the editor |
| `add(input): AppResult<Transaction>` | Validates; assigns id and timestamps; applies INV-06 for savings types; inserts |
| `update(id, input): AppResult<Transaction>` | Validates; preserves `created_at`; updates `updated_at`; applies INV-06 for old and new goal |
| `delete(id): AppResult<Transaction>` | Returns the deleted row for undo; applies INV-06 |
| `restore(transaction): AppResult<Unit>` | Re-inserts the same row; applies INV-06 |
| `observeHistory(filter): Flow<PagingData<TransactionItem>>` | Uses §8.3; page size 30 |
| `observeHistorySummary(filter): Flow<HistorySummary>` | Same filter as the list |
| `observeByGoal(goalId): Flow<List<TransactionItem>>` | Newest first |
| `observeBalanceTotals(): Flow<TypeTotals>` | All time |
| `observePeriodTotals(range): Flow<TypeTotals>` | Opening balance excluded from income |
| `observeDailyExpenseTotals(range): Flow<List<DailyTotal>>` | Sparse (only days with spending) |
| `observeExpenseByCategory(range): Flow<List<CategoryTotal>>` | Descending by amount |
| `observeExpenseTotal(range, categoryId): Flow<Long>` | `categoryId` null = all expenses |
| `observeSavedByGoal(): Flow<Map<String, Long>>` | Goal id → saved minor units |
| `getInRange(range): List<TransactionItem>` | For reports, newest first |

### 9.2 `CategoryRepository`

| Method | Behaviour |
|---|---|
| `observeAll(includeArchived): Flow<List<Category>>` | |
| `observeByKind(kind, includeArchived): Flow<List<Category>>` | |
| `getById(id): Category?` | |
| `add(input): AppResult<Category>` | INV-10 duplicate → `Validation(NAME_DUPLICATE)` |
| `update(id, input): AppResult<Category>` | Kind cannot change; INV-08, INV-10 |
| `setArchived(id, archived): AppResult<Unit>` | INV-08, INV-09 |
| `getUsage(id): CategoryUsage` | Transaction and budget counts |
| `delete(id, reassignToId): AppResult<Unit>` | INV-07, INV-08, INV-09. `reassignToId` must be an active category of the same kind |

### 9.3 `BudgetRepository`

| Method | Behaviour |
|---|---|
| `observeProgress(month: YearMonth): Flow<List<BudgetProgress>>` | Budgets covering the month plus spent (via `observeExpenseTotal`) and CALC-13..17; overall budget first, then category budgets by fraction used descending |
| `getById(id): Budget?` | |
| `create(input): AppResult<Budget>` | Validates; INV-11 overlap → `Conflict(BUDGET_OVERLAP)` |
| `changeMonthlyAmount(id, newAmountMinor, effectiveMonth): AppResult<Unit>` | If `effectiveMonth <=` the budget's start month: update in place. Otherwise, **in one transaction**: set the old row's `end_date` to the last day of the month before `effectiveMonth`, and insert a new row (same category, new amount, `start_date` = first day of `effectiveMonth`, `end_date` = the old row's previous `end_date`) |
| `updateCustom(id, input): AppResult<Budget>` | CUSTOM budgets only |
| `endMonthly(id, fromMonth): AppResult<Unit>` | If `fromMonth <=` start month: delete the row. Otherwise set `end_date` to the last day of the month before `fromMonth` |
| `delete(id): AppResult<Unit>` | Removes the budget entirely, including past months |

### 9.4 `SavingsRepository`

| Method | Behaviour |
|---|---|
| `observeGoals(includeArchived): Flow<List<GoalProgress>>` | Combines goals with `observeSavedByGoal` |
| `observeGoal(id): Flow<GoalProgress?>` | |
| `getGoal(id): SavingsGoal?` | For the editor |
| `create(input): AppResult<SavingsGoal>` | |
| `update(id, input): AppResult<SavingsGoal>` | |
| `setArchived(id, archived): AppResult<Unit>` | |
| `delete(id): AppResult<Unit>` | INV-14 (cascade) |

### 9.5 `PreferencesRepository`

| Member | Behaviour |
|---|---|
| `preferences: Flow<UserPreferences>` | Emits on any change; defaults when unset |
| `setThemeMode(mode)`, `setCurrency(code)`, `setOnboardingCompleted()`, `setLastBackupAt(epochMs)` | `suspend`, return `AppResult<Unit>` |

### 9.6 `DataManagementRepository`

| Method | Behaviour |
|---|---|
| `exportBackup(out: OutputStream): AppResult<Unit>` | Writes the JSON in §13; also records `last_backup_at` |
| `importBackup(input: InputStream, mode: ImportMode): AppResult<ImportSummary>` | Parses and validates **before** writing; one transaction; failure changes nothing |
| `deleteAllData(): AppResult<Unit>` | One transaction: delete transactions, budgets, goals, categories; re-seed default categories (the INV-13 exception); preferences are kept |

### 9.7 `ReportExporter`

`export(report: Report, format: ReportFormat, out: OutputStream): AppResult<Unit>` (suspend; runs on the IO dispatcher inside the implementation).

---

## 10. Seed data (`DefaultCategories`, written once by `DatabaseCallback.onCreate`)

Names come from string resources (`category_default_*`). Colours come from the palette in `DESIGN_SYSTEM.md` §3.5.

| Fixed id | Name | Kind | Colour | Icon key | `system_key` | sort |
|---|---|---|---|---|---|---|
| `cat_expense_food` | Food & Dining | EXPENSE | `#E69F00` | `restaurant` | null | 0 |
| `cat_expense_transport` | Transport | EXPENSE | `#56B4E9` | `directions_bus` | null | 1 |
| `cat_expense_bills` | Bills & Utilities | EXPENSE | `#0072B2` | `receipt` | null | 2 |
| `cat_expense_shopping` | Shopping | EXPENSE | `#CC79A7` | `shopping_bag` | null | 3 |
| `cat_expense_health` | Health | EXPENSE | `#009E73` | `health` | null | 4 |
| `cat_expense_entertainment` | Entertainment | EXPENSE | `#8E7CC3` | `movie` | null | 5 |
| `cat_expense_education` | Education | EXPENSE | `#D55E00` | `school` | null | 6 |
| `cat_expense_other` | Other | EXPENSE | `#999999` | `category` | null | 7 |
| `cat_income_salary` | Salary | INCOME | `#009E73` | `work` | null | 0 |
| `cat_income_allowance` | Allowance | INCOME | `#56B4E9` | `wallet` | null | 1 |
| `cat_income_business` | Business | INCOME | `#E69F00` | `store` | null | 2 |
| `cat_income_gifts` | Gifts | INCOME | `#CC79A7` | `card_giftcard` | null | 3 |
| `cat_income_other` | Other income | INCOME | `#999999` | `category` | null | 4 |
| `cat_income_opening` | Opening balance | INCOME | `#4DB6AC` | `account_balance` | `OPENING_BALANCE` | 5 |

The list exists **once**, in `DefaultCategories`. `DatabaseCallback` and `DataManagementRepositoryImpl.deleteAllData` both read it.

---

## 11. Preferences (DataStore, not Room)

One `DataStore<Preferences>` named `kaban_preferences`, accessed only through `PreferencesDataSource`.

| Key | Type | Default | Meaning |
|---|---|---|---|
| `theme_mode` | String | `SYSTEM` | `SYSTEM`, `LIGHT`, `DARK` |
| `currency_code` | String | `PHP` | ISO code from `SupportedCurrencies` |
| `onboarding_completed` | Boolean | false | Controls the start destination |
| `last_backup_at` | Long | absent | Epoch ms of the last JSON export |

---

## 12. Versioning and migrations

### 12.1 Rules
1. Version 1 is the baseline. Commit `app/schemas/com.aetherbyte.kaban.data.local.KabanDatabase/1.json`.
2. **Every schema change** bumps the version and, in the same task, adds: the migration (an `AutoMigration` for purely additive changes; a hand-written `Migration` for anything that transforms data), the new schema JSON, an updated `DATABASE.md`, and a `MigrationTest`.
3. No `fallbackToDestructiveMigration`. `./gradlew verifyRules` fails if the text appears anywhere in `app/src`.
4. A `MigrationTest` exists for every version pair and one test migrates from version 1 to the latest version.
5. Seeding happens only in `DatabaseCallback.onCreate`. Changes to defaults in later versions are done **in migrations**.
6. Instrumented migration tests must be **run on an emulator** and the result recorded in `docs/PROGRESS.md`.

### 12.2 Test hooks
`MigrationTestHelper` with the schema directory added to the `androidTest` assets (Gradle `sourceSets` entry for `app/schemas`).

### 12.3 Planned version 2 (only if Phase 10 is approved)
Adds `journal_entries` with `id TEXT PK`, `title TEXT`, `body TEXT`, `entry_date TEXT`, `linked_goal_id TEXT NULL → savings_goals ON DELETE SET NULL`, `linked_transaction_id TEXT NULL → transactions ON DELETE SET NULL`, `created_at`, `updated_at`. Index on `entry_date`. This also rehearses the migration process.

---

## 13. Backup file format (JSON, `backupSchemaVersion = 1`)

| Field | Type | Notes |
|---|---|---|
| `backupSchemaVersion` | Int | `1` |
| `appVersionName` | String | `BuildConfig.VERSION_NAME` |
| `createdAtEpochMs` | Long | |
| `currencyCode` | String | |
| `categories[]` | objects | Same fields as `categories` (camelCase: `id, name, kind, colorArgb, iconKey, systemKey, isArchived, sortOrder, createdAt, updatedAt`) |
| `transactions[]` | objects | `id, type, amountMinor, occurredOn, categoryId, goalId, description, note, createdAt, updatedAt` |
| `budgets[]` | objects | `id, periodType, categoryId, amountMinor, startDate, endDate, createdAt, updatedAt` |
| `savingsGoals[]` | objects | `id, name, targetAmountMinor, targetDate, description, colorArgb, iconKey, isArchived, createdAt, updatedAt` |

**Validation before any write (`BackupValidator`):** supported `backupSchemaVersion`; unique ids per array; INV-01..05, INV-12; every `categoryId` and `goalId` resolves inside the file (or, in merge mode, exists locally); at most one `OPENING_BALANCE` category; every goal's saved amount is ≥ 0 (INV-06); dates parse and are not in the future. Any failure aborts the whole import with `Validation` or `Storage` and **no row changes**.

**Import modes:** `REPLACE_ALL` deletes all rows, then inserts the file's rows (default; requires user confirmation). `MERGE` inserts rows whose id is missing locally; where the id exists it keeps the row with the larger `updatedAt`. In `MERGE` mode the file's `currencyCode` must equal the local currency, otherwise the import fails with `BACKUP_INVALID`. After any successful import `onboarding_completed` is set to true.

---

## 14. Assumptions and unresolved decisions

| Id | Assumption used by this package | If you disagree |
|---|---|---|
| A-1 | One currency per install, chosen at onboarding from `SupportedCurrencies` (PHP default) | Restrict to PHP only by hiding the picker; no schema change |
| A-2 | No future-dated transactions | Remove INV-05 and the date picker limit; revisit CALC-05 |
| A-3 | Savings deposits reduce the available balance | Would change CALC-05; must be decided before Phase 5 |
| A-4 | Monthly budget amount edits are versioned (§9.3) | Simplify `changeMonthlyAmount` to update in place |
| A-5 | Hard deletes with in-memory undo | Add `deleted_at` via a migration |
| A-6 | Budget cycle start day (mid-month pay cycles) is **not** in the MVP | Add a preference and extend `PeriodResolver` |
