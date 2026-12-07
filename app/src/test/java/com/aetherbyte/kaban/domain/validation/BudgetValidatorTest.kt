package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BudgetValidatorTest {

    private val validator = BudgetValidator()
    private val currency = SupportedCurrencies.PHP

    @Test
    fun `amount 0 returns AMOUNT_NOT_POSITIVE`() {
        val input = BudgetInput(periodType = BudgetPeriodType.MONTHLY, amountMinor = 0L)
        val issues = validator.validate(input, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_NOT_POSITIVE)), issues)
    }

    @Test
    fun `amount null returns AMOUNT_REQUIRED`() {
        val input = BudgetInput(periodType = BudgetPeriodType.MONTHLY, amountMinor = null)
        val issues = validator.validate(input, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED)), issues)
    }

    @Test
    fun `CUSTOM without dates returns PERIOD_REQUIRED`() {
        val input = BudgetInput(periodType = BudgetPeriodType.CUSTOM, amountMinor = 1000L, startDate = null, endDate = null)
        val issues = validator.validate(input, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.PERIOD, ValidationError.PERIOD_REQUIRED)), issues)
    }

    @Test
    fun `CUSTOM end before start returns PERIOD_INVALID`() {
        val input = BudgetInput(
            periodType = BudgetPeriodType.CUSTOM,
            amountMinor = 1000L,
            startDate = LocalDate.of(2026, 11, 20),
            endDate = LocalDate.of(2026, 11, 19)
        )
        val issues = validator.validate(input, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.PERIOD, ValidationError.PERIOD_INVALID)), issues)
    }

    @Test
    fun `CUSTOM start equals end is valid`() {
        val date = LocalDate.of(2026, 11, 20)
        val input = BudgetInput(
            periodType = BudgetPeriodType.CUSTOM,
            amountMinor = 1000L,
            startDate = date,
            endDate = date
        )
        val issues = validator.validate(input, currency)
        assertTrue(issues.isEmpty())
    }
}
