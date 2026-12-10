package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    private val validator = AuthValidator()

    @Test
    fun validateEmailSuccess() {
        assertTrue(validator.validateEmail("a@b.co").isEmpty())
        assertTrue(validator.validateEmail("name@example.com").isEmpty())
    }

    @Test
    fun validateEmailFailures() {
        val emptyIssues = validator.validateEmail("")
        assertEquals(1, emptyIssues.size)
        assertEquals(ValidationField.EMAIL, emptyIssues[0].field)
        assertEquals(ValidationError.EMAIL_REQUIRED, emptyIssues[0].error)

        val invalidCases = listOf("a@b", "a b@c.com", "@x.com", "a@.com", "   ")
        invalidCases.forEach { case ->
            val issues = validator.validateEmail(case)
            assertEquals(1, issues.size)
            assertEquals(ValidationField.EMAIL, issues[0].field)
            if (case.isBlank()) {
                assertEquals(ValidationError.EMAIL_REQUIRED, issues[0].error)
            } else {
                assertEquals(ValidationError.EMAIL_INVALID, issues[0].error)
            }
        }
    }

    @Test
    fun validatePassword() {
        assertTrue(validator.validatePassword("123456").isEmpty())

        val emptyIssues = validator.validatePassword("")
        assertEquals(1, emptyIssues.size)
        assertEquals(ValidationField.PASSWORD, emptyIssues[0].field)
        assertEquals(ValidationError.PASSWORD_REQUIRED, emptyIssues[0].error)

        val shortIssues = validator.validatePassword("12345")
        assertEquals(1, shortIssues.size)
        assertEquals(ValidationField.PASSWORD, shortIssues[0].field)
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, shortIssues[0].error)
    }

    @Test
    fun validateName() {
        assertTrue(validator.validateName("Alex").isEmpty())
        assertTrue(validator.validateName("a".repeat(60)).isEmpty())

        val emptyIssues = validator.validateName("   ")
        assertEquals(1, emptyIssues.size)
        assertEquals(ValidationField.NAME, emptyIssues[0].field)
        assertEquals(ValidationError.NAME_REQUIRED, emptyIssues[0].error)

        val longIssues = validator.validateName("a".repeat(61))
        assertEquals(1, longIssues.size)
        assertEquals(ValidationField.NAME, longIssues[0].field)
        assertEquals(ValidationError.NAME_TOO_LONG, longIssues[0].error)
    }
}
