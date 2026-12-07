package com.aetherbyte.kaban.data

import android.database.sqlite.SQLiteConstraintException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.TestDatabaseRule
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.calc.BalanceCalculator
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/*
 * Invariant Coverage Table (INV-01 .. INV-16):
 * -------------------------------------------------------------------------------------------------------------------------
 * Invariant | Description                                                 | Test class / method covering it
 * -------------------------------------------------------------------------------------------------------------------------
 * INV-01    | amount_minor > 0                                            | TransactionValidatorTest, BudgetValidatorTest, GoalValidatorTest, IntegrityTest#inv01_amountPositive
 * INV-02    | Amount <= 10,000,000 major units                            | TransactionValidatorTest#amountTooLarge, IntegrityTest#inv02_amountLimit
 * INV-03    | INCOME/EXPENSE rows have matching category_id, null goal_id | TransactionValidatorTest, IntegrityTest#inv03_incomeExpenseCategoryKindMatch
 * INV-04    | SAVINGS_* rows have goal_id, null category_id               | TransactionValidatorTest, IntegrityTest#inv04_savingsGoalMatch
 * INV-05    | occurred_on <= today                                        | TransactionValidatorTest, IntegrityTest#inv05_dateNotInFuture
 * INV-06    | Savings amount >= 0 (atomic update/delete/restore check)   | TransactionRepositoryTest, IntegrityTest#inv06_savingsAtomicity
 * INV-07    | Category delete with/without reassignment                   | IntegrityTest#categoryDelete_inUseNoTarget_fails, categoryDelete_withTarget_movesTransactionsAndDeletesBudgets
 * INV-08    | System category protected (no delete/rename/archive)       | IntegrityTest#categoryDelete_systemCategory_protected
 * INV-09    | At least one active category per kind                       | IntegrityTest#categoryDelete_lastActiveCategory_fails
 * INV-10    | Unique category names per kind (case-insensitive)           | CategoryRepositoryTest#insertDuplicateName_sameKind_rejected
 * INV-11    | At most one MONTHLY budget per category/overall per month   | BudgetRepositoryTest#createOverlappingMonthlyBudget_conflict
 * INV-12    | CUSTOM budget end_date >= start_date                        | BudgetValidatorTest#customBudget_validDates
 * INV-13    | Default categories seeded once, not re-seeded on delete all  | SeedingTest#deleteCategories_reopenDatabase_notReseeded
 * INV-14    | Goal delete cascades to transactions, balance rises         | SavingsRepositoryTest, IntegrityTest#goalDelete_cascadesTransactions
 * INV-15    | Currency set at onboarding, preserved                        | PreferencesDataSourceTest, OnboardingViewModelTest
 * INV-16    | Multi-row writes atomic withTransaction                     | TransactionRepositoryTest, BudgetRepositoryTest, CategoryRepositoryTest
 * -------------------------------------------------------------------------------------------------------------------------
 */
@RunWith(AndroidJUnit4::class)
class IntegrityTest {

    @get:Rule
    val testDb = TestDatabaseRule()

    private val balanceCalculator = BalanceCalculator()

    @Test(expected = SQLiteConstraintException::class)
    fun foreignKey_deleteCategoryReferencedByTransaction_fails() {
        val catId = "cat_fk_test"
        testDb.database.categoryDao().insert(
            CategoryEntity(
                id = catId,
                name = "FK Test",
                kind = CategoryKind.EXPENSE,
                colorArgb = -1,
                iconKey = "test",
                systemKey = null,
                isArchived = false,
                sortOrder = 10,
                createdAt = 1000,
                updatedAt = 1000
            )
        )
        testDb.database.transactionDao().insert(
            TransactionEntity(
                id = "tx_fk_test",
                type = TransactionType.EXPENSE,
                amountMinor = 1000,
                occurredOn = LocalDate.of(2026, 11, 1),
                categoryId = catId,
                goalId = null,
                description = "FK test",
                note = null,
                createdAt = 1000,
                updatedAt = 1000
            )
        )

        testDb.database.categoryDao().deleteById(catId)
    }

    @Test
    fun foreignKey_deleteGoalWithTransactions_cascades() {
        val goalId = "goal_fk_test"
        testDb.database.savingsGoalDao().insert(
            SavingsGoalEntity(
                id = goalId,
                name = "Goal FK Test",
                targetAmountMinor = 500000,
                targetDate = null,
                description = null,
                colorArgb = -1,
                iconKey = "shield",
                isArchived = false,
                createdAt = 1000,
                updatedAt = 1000
            )
        )
        testDb.database.transactionDao().insert(
            TransactionEntity(
                id = "tx_goal_fk_test",
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 100000,
                occurredOn = LocalDate.of(2026, 11, 1),
                categoryId = null,
                goalId = goalId,
                description = "Goal FK deposit",
                note = null,
                createdAt = 1000,
                updatedAt = 1000
            )
        )

        testDb.database.savingsGoalDao().deleteById(goalId)

        val tx = testDb.database.transactionDao().getById("tx_goal_fk_test")
        assertNull(tx)
    }

    @Test
    fun goalDelete_cascadesTransactions_andBalanceRises() = runBlocking {
        val goalResult = testDb.savingsRepository.create(
            GoalInput(
                name = "Laptop Goal",
                targetAmountMinor = 1000000,
                colorArgb = -1,
                iconKey = "laptop"
            )
        )
        assertTrue(goalResult is AppResult.Success)
        val goalId = (goalResult as AppResult.Success).value.id

        // Add income
        testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.INCOME,
                amountMinor = 500000,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_income_opening"
            )
        )
        // Add deposit
        testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 100000,
                date = LocalDate.of(2026, 11, 2),
                goalId = goalId
            )
        )

        val availableBefore = balanceCalculator.availableBalance(testDb.transactionRepository.observeBalanceTotals().first())
        assertEquals(400000L, availableBefore)

        testDb.savingsRepository.delete(goalId)

        val availableAfter = balanceCalculator.availableBalance(testDb.transactionRepository.observeBalanceTotals().first())
        assertEquals(500000L, availableAfter)
    }

    @Test
    fun categoryDelete_inUseNoTarget_fails() = runBlocking {
        val catResult = testDb.categoryRepository.add(
            CategoryInput(
                name = "Custom Expense Cat",
                kind = CategoryKind.EXPENSE,
                colorArgb = -1,
                iconKey = "star"
            )
        )
        assertTrue(catResult is AppResult.Success)
        val catId = (catResult as AppResult.Success).value.id

        testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 5000,
                date = LocalDate.of(2026, 11, 1),
                categoryId = catId
            )
        )

        val deleteRes = testDb.categoryRepository.delete(catId, reassignToId = null)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_IN_USE)), deleteRes)
    }

    @Test
    fun categoryDelete_withTarget_movesTransactionsAndDeletesBudgets() = runBlocking {
        val cat1Result = testDb.categoryRepository.add(
            CategoryInput(name = "Cat 1", kind = CategoryKind.EXPENSE, colorArgb = -1, iconKey = "star")
        )
        val cat2Result = testDb.categoryRepository.add(
            CategoryInput(name = "Cat 2", kind = CategoryKind.EXPENSE, colorArgb = -1, iconKey = "star")
        )
        val cat1Id = (cat1Result as AppResult.Success).value.id
        val cat2Id = (cat2Result as AppResult.Success).value.id

        val txResult = testDb.transactionRepository.add(
            TransactionInput(type = TransactionType.EXPENSE, amountMinor = 5000, date = LocalDate.of(2026, 11, 1), categoryId = cat1Id)
        )
        val txId = (txResult as AppResult.Success).value.id

        testDb.budgetRepository.create(
            BudgetInput(periodType = BudgetPeriodType.MONTHLY, categoryId = cat1Id, amountMinor = 20000, startDate = LocalDate.of(2026, 11, 1))
        )

        val deleteRes = testDb.categoryRepository.delete(cat1Id, reassignToId = cat2Id)
        assertTrue(deleteRes is AppResult.Success)

        val movedTx = testDb.transactionRepository.getById(txId)
        assertEquals(cat2Id, movedTx?.categoryId)

        val cat1Budget = testDb.database.budgetDao().observeCovering(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)).first()
            .firstOrNull { it.categoryId == cat1Id }
        assertNull(cat1Budget)
    }

    @Test
    fun categoryDelete_systemCategory_protected() = runBlocking {
        val deleteRes = testDb.categoryRepository.delete("cat_income_opening", reassignToId = null)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED)), deleteRes)
    }

    @Test
    fun categoryDelete_lastActiveCategory_fails() = runBlocking {
        val incomeCategories = testDb.categoryRepository.observeByKind(CategoryKind.INCOME, includeArchived = false).first()
        // Archive all except one non-system income category
        for (cat in incomeCategories) {
            if (cat.systemKey == null && cat != incomeCategories.last()) {
                testDb.categoryRepository.setArchived(cat.id, true)
            }
        }
        val remaining = testDb.categoryRepository.observeByKind(CategoryKind.INCOME, includeArchived = false).first()
            .filter { it.systemKey == null }

        if (remaining.isNotEmpty()) {
            val lastCat = remaining.first()
            val archiveRes = testDb.categoryRepository.setArchived(lastCat.id, true)
            assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.LAST_ACTIVE_CATEGORY)), archiveRes)
        }
    }

    @Test
    fun inv01_amountPositive() = runBlocking {
        val res = testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 0L,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_expense_food"
            )
        )
        assertTrue(res is AppResult.Failure)
    }

    @Test
    fun inv02_amountLimit() = runBlocking {
        val res = testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 1_000_000_000_000L,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_expense_food"
            )
        )
        assertTrue(res is AppResult.Failure)
    }

    @Test
    fun inv03_incomeExpenseCategoryKindMatch() = runBlocking {
        val res = testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 1000L,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_income_allowance"
            )
        )
        assertTrue(res is AppResult.Failure)
    }

    @Test
    fun inv04_savingsGoalMatch() = runBlocking {
        val res = testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 1000L,
                date = LocalDate.of(2026, 11, 1),
                categoryId = "cat_expense_food",
                goalId = null
            )
        )
        assertTrue(res is AppResult.Failure)
    }

    @Test
    fun inv05_dateNotInFuture() = runBlocking {
        val futureDate = testDb.clock.instant().atZone(testDb.clock.zone).toLocalDate().plusDays(5)
        val res = testDb.transactionRepository.add(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 1000L,
                date = futureDate,
                categoryId = "cat_expense_food"
            )
        )
        assertTrue(res is AppResult.Failure)
    }

    @Test
    fun inv06_savingsAtomicity() = runBlocking {
        val goalResult = testDb.savingsRepository.create(
            GoalInput(name = "Atomicity Goal", targetAmountMinor = 500000, colorArgb = -1, iconKey = "shield")
        )
        val goalId = (goalResult as AppResult.Success).value.id

        testDb.transactionRepository.add(
            TransactionInput(type = TransactionType.SAVINGS_DEPOSIT, amountMinor = 50000, date = LocalDate.of(2026, 11, 1), goalId = goalId)
        )

        val res = testDb.transactionRepository.add(
            TransactionInput(type = TransactionType.SAVINGS_WITHDRAWAL, amountMinor = 100000, date = LocalDate.of(2026, 11, 2), goalId = goalId)
        )
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED)), res)
    }
}
