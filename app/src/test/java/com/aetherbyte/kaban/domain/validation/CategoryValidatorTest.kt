package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryValidatorTest {

    private val validator = CategoryValidator()

    @Test
    fun `blank name returns NAME_REQUIRED`() {
        val input = CategoryInput(name = "  ", kind = CategoryKind.EXPENSE, colorArgb = 0, iconKey = "category")
        val issues = validator.validate(input)
        assertEquals(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_REQUIRED)), issues)
    }

    @Test
    fun `41 chars name returns NAME_TOO_LONG`() {
        val input = CategoryInput(name = "a".repeat(41), kind = CategoryKind.EXPENSE, colorArgb = 0, iconKey = "category")
        val issues = validator.validate(input)
        assertEquals(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_TOO_LONG)), issues)
    }

    @Test
    fun `trimmed name Pets is valid`() {
        val input = CategoryInput(name = " Pets ", kind = CategoryKind.EXPENSE, colorArgb = 0, iconKey = "category")
        val issues = validator.validate(input)
        assertTrue(issues.isEmpty())
    }
}
