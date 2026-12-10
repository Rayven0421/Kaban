package com.aetherbyte.kaban.core.common

import com.aetherbyte.kaban.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorMappingTest {

    @Test
    fun explicitConflictReasonMappings() {
        assertEquals(R.string.error_insufficient_saved, (ConflictReason.INSUFFICIENT_SAVED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_category_in_use, (ConflictReason.CATEGORY_IN_USE.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_category_protected, (ConflictReason.CATEGORY_PROTECTED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_last_active_category, (ConflictReason.LAST_ACTIVE_CATEGORY.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_budget_overlap, (ConflictReason.BUDGET_OVERLAP.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_signed_in_blocked, (ConflictReason.SIGNED_IN_BLOCKED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_not_signed_in, (ConflictReason.NOT_SIGNED_IN.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_offline, (ConflictReason.OFFLINE.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_currency_mismatch, (ConflictReason.CURRENCY_MISMATCH.toUiText() as UiText.Resource).id)
        assertEquals(R.string.error_cloud_unavailable, (ConflictReason.CLOUD_UNAVAILABLE.toUiText() as UiText.Resource).id)
    }

    @Test
    fun explicitValidationErrorMappings() {
        assertEquals(R.string.validation_amount_required, (ValidationError.AMOUNT_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_amount_invalid_format, (ValidationError.AMOUNT_INVALID_FORMAT.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_date_required, (ValidationError.DATE_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_description_too_long, (ValidationError.DESCRIPTION_TOO_LONG.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_category_required, (ValidationError.CATEGORY_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_email_required, (ValidationError.EMAIL_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_email_invalid, (ValidationError.EMAIL_INVALID.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_password_required, (ValidationError.PASSWORD_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_password_too_short, (ValidationError.PASSWORD_TOO_SHORT.toUiText() as UiText.Resource).id)
    }

    @Test
    fun explicitAuthErrorReasonMappings() {
        assertEquals(R.string.auth_error_invalid_credentials, (AuthErrorReason.INVALID_CREDENTIALS.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_invalid_email, (AuthErrorReason.INVALID_EMAIL.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_weak_password, (AuthErrorReason.WEAK_PASSWORD.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_email_in_use, (AuthErrorReason.EMAIL_IN_USE.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_user_not_found, (AuthErrorReason.USER_NOT_FOUND.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_account_disabled, (AuthErrorReason.ACCOUNT_DISABLED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_account_exists_with_different_credential, (AuthErrorReason.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_too_many_requests, (AuthErrorReason.TOO_MANY_REQUESTS.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_requires_recent_login, (AuthErrorReason.REQUIRES_RECENT_LOGIN.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_network, (AuthErrorReason.NETWORK.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_cancelled, (AuthErrorReason.CANCELLED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.auth_error_unknown, (AuthErrorReason.UNKNOWN.toUiText() as UiText.Resource).id)
    }

    @Test
    fun allConflictReasonsMapWithoutThrowing() {
        ConflictReason.entries.forEach { reason ->
            val uiText = reason.toUiText()
            assertTrue(uiText is UiText.Resource)
        }
    }

    @Test
    fun allValidationErrorsMapWithoutThrowing() {
        ValidationError.entries.forEach { error ->
            val uiText = error.toUiText()
            assertTrue(uiText is UiText.Resource)
        }
    }

    @Test
    fun allAuthErrorReasonsMapWithoutThrowing() {
        AuthErrorReason.entries.forEach { reason ->
            val uiText = reason.toUiText()
            assertTrue(uiText is UiText.Resource)
            val appErrorText = AppError.Auth(reason).toUiText()
            assertTrue(appErrorText is UiText.Resource)
        }
    }
}
