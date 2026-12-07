package com.aetherbyte.kaban.data.backup

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupValidatorTest {

    private val validator = BackupValidator()
    private val today = LocalDate.of(2026, 11, 20)
    private val currency = "PHP"

    private val validCategory = BackupCategory(
        id = "cat_1",
        name = "Food",
        kind = CategoryKind.EXPENSE.name,
        colorArgb = -1,
        iconKey = "food",
        systemKey = null,
        isArchived = false,
        sortOrder = 0,
        createdAt = 1000,
        updatedAt = 1000
    )

    private val validIncomeCategory = BackupCategory(
        id = "cat_2",
        name = "Salary",
        kind = CategoryKind.INCOME.name,
        colorArgb = -1,
        iconKey = "work",
        systemKey = null,
        isArchived = false,
        sortOrder = 1,
        createdAt = 1000,
        updatedAt = 1000
    )

    private val validGoal = BackupSavingsGoal(
        id = "goal_1",
        name = "Laptop",
        targetAmountMinor = 500000,
        targetDate = "2027-01-01",
        description = "New PC",
        colorArgb = -1,
        iconKey = "laptop",
        isArchived = false,
        createdAt = 1000,
        updatedAt = 1000
    )

    private val validTx = BackupTransaction(
        id = "tx_1",
        type = TransactionType.EXPENSE.name,
        amountMinor = 15000,
        occurredOn = "2026-11-15",
        categoryId = "cat_1",
        goalId = null,
        description = "Lunch",
        note = null,
        createdAt = 1000,
        updatedAt = 1000
    )

    private val validDoc = BackupDocument(
        backupSchemaVersion = 1,
        appVersionName = "1.0.0",
        createdAtEpochMs = 1700000000000,
        currencyCode = currency,
        categories = listOf(validCategory, validIncomeCategory),
        transactions = listOf(validTx),
        budgets = emptyList(),
        savingsGoals = listOf(validGoal)
    )

    @Test
    fun validate_validDocument_returnsSuccess() {
        val result = validator.validate(validDoc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Success)
    }

    @Test
    fun validate_unsupportedSchemaVersion_returnsUnsupportedVersion() {
        val doc = validDoc.copy(backupSchemaVersion = 99)
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_UNSUPPORTED_VERSION),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_mergeModeWithDifferentCurrency_returnsBackupInvalid() {
        val doc = validDoc.copy(currencyCode = "USD")
        val result = validator.validate(doc, today, ImportMode.MERGE, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_duplicateCategoryIds_returnsBackupInvalid() {
        val doc = validDoc.copy(categories = listOf(validCategory, validCategory.copy(name = "Food 2")))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_unknownCategoryInTransaction_replaceAllMode_returnsBackupInvalid() {
        val tx = validTx.copy(categoryId = "cat_unknown")
        val doc = validDoc.copy(transactions = listOf(tx))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_unknownCategoryInTransaction_mergeMode_resolvesFromExisting() {
        val tx = validTx.copy(categoryId = "cat_existing")
        val doc = validDoc.copy(transactions = listOf(tx))
        val result = validator.validate(
            doc,
            today,
            ImportMode.MERGE,
            currency,
            existingCategoryIds = setOf("cat_existing")
        )
        assertTrue(result is AppResult.Success)
    }

    @Test
    fun validate_categoryKindMismatch_returnsBackupInvalid() {
        // EXPENSE transaction referencing an INCOME category
        val tx = validTx.copy(categoryId = "cat_2")
        val doc = validDoc.copy(transactions = listOf(tx))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_futureDatedTransaction_returnsBackupInvalid() {
        val tx = validTx.copy(occurredOn = "2026-11-21")
        val doc = validDoc.copy(transactions = listOf(tx))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_savingsWithdrawalExceedingDeposits_returnsBackupInvalid() {
        val withdrawalTx = BackupTransaction(
            id = "tx_w",
            type = TransactionType.SAVINGS_WITHDRAWAL.name,
            amountMinor = 50000,
            occurredOn = "2026-11-15",
            categoryId = null,
            goalId = "goal_1",
            description = "Withdrawal",
            note = null,
            createdAt = 1000,
            updatedAt = 1000
        )
        val doc = validDoc.copy(transactions = listOf(withdrawalTx))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }

    @Test
    fun validate_customBudgetWithoutEndDate_returnsBackupInvalid() {
        val b = BackupBudget(
            id = "b_1",
            periodType = BudgetPeriodType.CUSTOM.name,
            categoryId = "cat_1",
            amountMinor = 100000,
            startDate = "2026-11-01",
            endDate = "",
            createdAt = 1000,
            updatedAt = 1000
        )
        val doc = validDoc.copy(budgets = listOf(b))
        val result = validator.validate(doc, today, ImportMode.REPLACE_ALL, currency)
        assertTrue(result is AppResult.Failure)
        assertEquals(
            AppError.Conflict(ConflictReason.BACKUP_INVALID),
            (result as AppResult.Failure).error
        )
    }
}
