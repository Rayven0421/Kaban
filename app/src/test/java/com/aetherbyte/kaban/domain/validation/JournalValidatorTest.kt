package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.JournalInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class JournalValidatorTest {

    private val validator = JournalValidator()

    @Test
    fun `blank title returns TITLE_REQUIRED`() {
        val input = JournalInput(title = "   ", body = "Some body", entryDate = LocalDate.now())
        val issues = validator.validate(input)
        assertEquals(listOf(ValidationIssue(ValidationField.TITLE, ValidationError.TITLE_REQUIRED)), issues)
    }

    @Test
    fun `title over 80 chars returns TITLE_TOO_LONG`() {
        val input = JournalInput(title = "a".repeat(81), body = "Some body", entryDate = LocalDate.now())
        val issues = validator.validate(input)
        assertEquals(listOf(ValidationIssue(ValidationField.TITLE, ValidationError.TITLE_TOO_LONG)), issues)
    }

    @Test
    fun `body over 5000 chars returns BODY_TOO_LONG`() {
        val input = JournalInput(title = "Valid Title", body = "a".repeat(5001), entryDate = LocalDate.now())
        val issues = validator.validate(input)
        assertEquals(listOf(ValidationIssue(ValidationField.BODY, ValidationError.BODY_TOO_LONG)), issues)
    }

    @Test
    fun `valid input produces no issues`() {
        val input = JournalInput(title = "Valid Title", body = "Valid body content", entryDate = LocalDate.now())
        val issues = validator.validate(input)
        assertTrue(issues.isEmpty())
    }
}
