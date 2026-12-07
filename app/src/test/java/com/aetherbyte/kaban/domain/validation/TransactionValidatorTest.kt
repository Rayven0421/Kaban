package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TransactionValidatorTest {

    private val validator = TransactionValidator()
    private val today = LocalDate.of(2026, 11, 20)
    private val currency = SupportedCurrencies.PHP

    @Test
    fun `valid EXPENSE returns empty issues`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 25050L,
            date = today,
            categoryId = "cat_1",
            description = "Lunch"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `amountMinor null returns AMOUNT_REQUIRED`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = null,
            date = today,
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED)), issues)
    }

    @Test
    fun `amount 0 returns AMOUNT_NOT_POSITIVE`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 0L,
            date = today,
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_NOT_POSITIVE)), issues)
    }

    @Test
    fun `amount max plus 1 returns AMOUNT_TOO_LARGE`() {
        val maxAmount = ValidationLimits.maxAmountMinor(currency)
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = maxAmount + 1L,
            date = today,
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_TOO_LARGE)), issues)
    }

    @Test
    fun `date null returns DATE_REQUIRED`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = null,
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.DATE, ValidationError.DATE_REQUIRED)), issues)
    }

    @Test
    fun `date in future returns DATE_IN_FUTURE`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = LocalDate.of(2026, 11, 21),
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.DATE, ValidationError.DATE_IN_FUTURE)), issues)
    }

    @Test
    fun `date today returns valid`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `description of 200 characters is valid`() {
        val desc = "a".repeat(200)
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_1",
            description = desc
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `description of 201 characters returns DESCRIPTION_TOO_LONG`() {
        val desc = "a".repeat(201)
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_1",
            description = desc
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.DESCRIPTION, ValidationError.DESCRIPTION_TOO_LONG)), issues)
    }

    @Test
    fun `note of 1001 characters returns NOTE_TOO_LONG`() {
        val note = "a".repeat(1001)
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_1",
            note = note
        )
        val issues = validator.validate(input, today, currency, CategoryKind.EXPENSE)
        assertEquals(listOf(ValidationIssue(ValidationField.NOTE, ValidationError.NOTE_TOO_LONG)), issues)
    }

    @Test
    fun `INCOME with categoryId null returns CATEGORY_REQUIRED`() {
        val input = TransactionInput(
            type = TransactionType.INCOME,
            amountMinor = 1000L,
            date = today,
            categoryId = null
        )
        val issues = validator.validate(input, today, currency, CategoryKind.INCOME)
        assertEquals(listOf(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_REQUIRED)), issues)
    }

    @Test
    fun `EXPENSE with categoryKind INCOME returns CATEGORY_KIND_MISMATCH`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_income"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.INCOME)
        assertEquals(listOf(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_KIND_MISMATCH)), issues)
    }

    @Test
    fun `INCOME with goalId returns GOAL_NOT_ALLOWED`() {
        val input = TransactionInput(
            type = TransactionType.INCOME,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_income",
            goalId = "goal_1"
        )
        val issues = validator.validate(input, today, currency, CategoryKind.INCOME)
        assertEquals(listOf(ValidationIssue(ValidationField.GOAL, ValidationError.GOAL_NOT_ALLOWED)), issues)
    }

    @Test
    fun `SAVINGS_DEPOSIT with goalId null returns GOAL_REQUIRED`() {
        val input = TransactionInput(
            type = TransactionType.SAVINGS_DEPOSIT,
            amountMinor = 1000L,
            date = today,
            goalId = null
        )
        val issues = validator.validate(input, today, currency, null)
        assertEquals(listOf(ValidationIssue(ValidationField.GOAL, ValidationError.GOAL_REQUIRED)), issues)
    }

    @Test
    fun `SAVINGS_WITHDRAWAL with categoryId returns CATEGORY_NOT_ALLOWED`() {
        val input = TransactionInput(
            type = TransactionType.SAVINGS_WITHDRAWAL,
            amountMinor = 1000L,
            date = today,
            categoryId = "cat_1",
            goalId = "goal_1"
        )
        val issues = validator.validate(input, today, currency, null)
        assertEquals(listOf(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_NOT_ALLOWED)), issues)
    }

    @Test
    fun `amount null and date null and category null returns all three issues`() {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = null,
            date = null,
            categoryId = null
        )
        val issues = validator.validate(input, today, currency, null)
        val expected = listOf(
            ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED),
            ValidationIssue(ValidationField.DATE, ValidationError.DATE_REQUIRED),
            ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_REQUIRED)
        )
        assertEquals(expected, issues)
    }
}
