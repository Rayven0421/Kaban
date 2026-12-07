package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoalValidatorTest {

    private val validator = GoalValidator()
    private val today = LocalDate.of(2026, 11, 20)
    private val currency = SupportedCurrencies.PHP

    @Test
    fun `blank name returns NAME_REQUIRED`() {
        val input = GoalInput(name = "   ", targetAmountMinor = 1000L, colorArgb = 0, iconKey = "goal")
        val issues = validator.validate(input, today, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_REQUIRED)), issues)
    }

    @Test
    fun `target null returns TARGET_AMOUNT AMOUNT_REQUIRED`() {
        val input = GoalInput(name = "Goal", targetAmountMinor = null, colorArgb = 0, iconKey = "goal")
        val issues = validator.validate(input, today, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.TARGET_AMOUNT, ValidationError.AMOUNT_REQUIRED)), issues)
    }

    @Test
    fun `target date equal today returns TARGET_DATE_NOT_FUTURE`() {
        val input = GoalInput(name = "Goal", targetAmountMinor = 1000L, targetDate = today, colorArgb = 0, iconKey = "goal")
        val issues = validator.validate(input, today, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.TARGET_DATE, ValidationError.TARGET_DATE_NOT_FUTURE)), issues)
    }

    @Test
    fun `target date earlier than today returns TARGET_DATE_NOT_FUTURE`() {
        val input = GoalInput(name = "Goal", targetAmountMinor = 1000L, targetDate = LocalDate.of(2026, 11, 19), colorArgb = 0, iconKey = "goal")
        val issues = validator.validate(input, today, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.TARGET_DATE, ValidationError.TARGET_DATE_NOT_FUTURE)), issues)
    }

    @Test
    fun `target date tomorrow is valid`() {
        val input = GoalInput(name = "Goal", targetAmountMinor = 1000L, targetDate = LocalDate.of(2026, 11, 21), colorArgb = 0, iconKey = "goal")
        val issues = validator.validate(input, today, currency)
        assertTrue(issues.isEmpty())
    }

    @Test
    fun `description 201 chars returns DESCRIPTION_TOO_LONG`() {
        val input = GoalInput(
            name = "Goal",
            targetAmountMinor = 1000L,
            description = "a".repeat(201),
            colorArgb = 0,
            iconKey = "goal"
        )
        val issues = validator.validate(input, today, currency)
        assertEquals(listOf(ValidationIssue(ValidationField.DESCRIPTION, ValidationError.DESCRIPTION_TOO_LONG)), issues)
    }
}
