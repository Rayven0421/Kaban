package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import javax.inject.Inject

class AuthValidator @Inject constructor() {

    fun validateEmail(email: String): List<ValidationIssue> {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) {
            return listOf(ValidationIssue(ValidationField.EMAIL, ValidationError.EMAIL_REQUIRED))
        }
        if (email.contains(" ")) {
            return listOf(ValidationIssue(ValidationField.EMAIL, ValidationError.EMAIL_INVALID))
        }
        val parts = trimmed.split("@")
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return listOf(ValidationIssue(ValidationField.EMAIL, ValidationError.EMAIL_INVALID))
        }
        val domain = parts[1]
        val dotIndex = domain.indexOf('.')
        if (dotIndex <= 0 || dotIndex == domain.length - 1) {
            return listOf(ValidationIssue(ValidationField.EMAIL, ValidationError.EMAIL_INVALID))
        }
        return emptyList()
    }

    fun validatePassword(password: String): List<ValidationIssue> {
        if (password.isEmpty()) {
            return listOf(ValidationIssue(ValidationField.PASSWORD, ValidationError.PASSWORD_REQUIRED))
        }
        if (password.length < 6) {
            return listOf(ValidationIssue(ValidationField.PASSWORD, ValidationError.PASSWORD_TOO_SHORT))
        }
        return emptyList()
    }

    fun validateName(name: String): List<ValidationIssue> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_REQUIRED))
        }
        if (trimmed.length > 60) {
            return listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_TOO_LONG))
        }
        return emptyList()
    }
}
