package com.aetherbyte.kaban.core.common

import com.aetherbyte.kaban.R

fun AppError.toUiText(): UiText = when (this) {
    is AppError.Storage -> UiText.Resource(R.string.error_storage)
    is AppError.Unknown -> UiText.Resource(R.string.error_unknown)
    is AppError.NotFound -> UiText.Resource(R.string.error_not_found)
    is AppError.Conflict -> reason.toUiText()
    is AppError.Auth -> reason.toUiText()
    is AppError.Validation -> issues.firstOrNull()?.toUiText() ?: UiText.Resource(R.string.error_unknown)
}

fun ConflictReason.toUiText(): UiText = when (this) {
    ConflictReason.INSUFFICIENT_SAVED -> UiText.Resource(R.string.error_insufficient_saved)
    ConflictReason.CATEGORY_IN_USE -> UiText.Resource(R.string.error_category_in_use)
    ConflictReason.CATEGORY_PROTECTED -> UiText.Resource(R.string.error_category_protected)
    ConflictReason.LAST_ACTIVE_CATEGORY -> UiText.Resource(R.string.error_last_active_category)
    ConflictReason.BUDGET_OVERLAP -> UiText.Resource(R.string.error_budget_overlap)
    ConflictReason.BACKUP_INVALID -> UiText.Resource(R.string.error_backup_invalid)
    ConflictReason.BACKUP_UNSUPPORTED_VERSION -> UiText.Resource(R.string.error_backup_unsupported_version)
    ConflictReason.SIGNED_IN_BLOCKED -> UiText.Resource(R.string.error_signed_in_blocked)
    ConflictReason.NOT_SIGNED_IN -> UiText.Resource(R.string.error_not_signed_in)
    ConflictReason.OFFLINE -> UiText.Resource(R.string.error_offline)
    ConflictReason.CURRENCY_MISMATCH -> UiText.Resource(R.string.error_currency_mismatch)
    ConflictReason.CLOUD_UNAVAILABLE -> UiText.Resource(R.string.error_cloud_unavailable)
}

fun AuthErrorReason.toUiText(): UiText = when (this) {
    AuthErrorReason.INVALID_CREDENTIALS -> UiText.Resource(R.string.auth_error_invalid_credentials)
    AuthErrorReason.INVALID_EMAIL -> UiText.Resource(R.string.auth_error_invalid_email)
    AuthErrorReason.WEAK_PASSWORD -> UiText.Resource(R.string.auth_error_weak_password)
    AuthErrorReason.EMAIL_IN_USE -> UiText.Resource(R.string.auth_error_email_in_use)
    AuthErrorReason.USER_NOT_FOUND -> UiText.Resource(R.string.auth_error_user_not_found)
    AuthErrorReason.ACCOUNT_DISABLED -> UiText.Resource(R.string.auth_error_account_disabled)
    AuthErrorReason.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL -> UiText.Resource(R.string.auth_error_account_exists_with_different_credential)
    AuthErrorReason.TOO_MANY_REQUESTS -> UiText.Resource(R.string.auth_error_too_many_requests)
    AuthErrorReason.REQUIRES_RECENT_LOGIN -> UiText.Resource(R.string.auth_error_requires_recent_login)
    AuthErrorReason.NETWORK -> UiText.Resource(R.string.auth_error_network)
    AuthErrorReason.CANCELLED -> UiText.Resource(R.string.auth_error_cancelled)
    AuthErrorReason.UNKNOWN -> UiText.Resource(R.string.auth_error_unknown)
}

fun ValidationIssue.toUiText(): UiText = error.toUiText()

fun ValidationError.toUiText(): UiText = when (this) {
    ValidationError.AMOUNT_REQUIRED -> UiText.Resource(R.string.validation_amount_required)
    ValidationError.AMOUNT_INVALID_FORMAT -> UiText.Resource(R.string.validation_amount_invalid_format)
    ValidationError.AMOUNT_NOT_POSITIVE -> UiText.Resource(R.string.validation_amount_not_positive)
    ValidationError.AMOUNT_TOO_MANY_DECIMALS -> UiText.Resource(R.string.validation_amount_too_many_decimals)
    ValidationError.AMOUNT_TOO_LARGE -> UiText.Resource(R.string.validation_amount_too_large)
    ValidationError.DATE_REQUIRED -> UiText.Resource(R.string.validation_date_required)
    ValidationError.DATE_IN_FUTURE -> UiText.Resource(R.string.validation_date_in_future)
    ValidationError.DESCRIPTION_TOO_LONG -> UiText.Resource(R.string.validation_description_too_long)
    ValidationError.NOTE_TOO_LONG -> UiText.Resource(R.string.validation_note_too_long)
    ValidationError.CATEGORY_REQUIRED -> UiText.Resource(R.string.validation_category_required)
    ValidationError.CATEGORY_KIND_MISMATCH -> UiText.Resource(R.string.validation_category_kind_mismatch)
    ValidationError.CATEGORY_NOT_ALLOWED -> UiText.Resource(R.string.validation_category_not_allowed)
    ValidationError.GOAL_REQUIRED -> UiText.Resource(R.string.validation_goal_required)
    ValidationError.GOAL_NOT_ALLOWED -> UiText.Resource(R.string.validation_goal_not_allowed)
    ValidationError.NAME_REQUIRED -> UiText.Resource(R.string.validation_name_required)
    ValidationError.NAME_TOO_LONG -> UiText.Resource(R.string.validation_name_too_long)
    ValidationError.NAME_DUPLICATE -> UiText.Resource(R.string.validation_name_duplicate)
    ValidationError.TARGET_DATE_NOT_FUTURE -> UiText.Resource(R.string.validation_target_date_not_future)
    ValidationError.PERIOD_REQUIRED -> UiText.Resource(R.string.validation_period_required)
    ValidationError.PERIOD_INVALID -> UiText.Resource(R.string.validation_period_invalid)
    ValidationError.EMAIL_REQUIRED -> UiText.Resource(R.string.validation_email_required)
    ValidationError.EMAIL_INVALID -> UiText.Resource(R.string.validation_email_invalid)
    ValidationError.PASSWORD_REQUIRED -> UiText.Resource(R.string.validation_password_required)
    ValidationError.PASSWORD_TOO_SHORT -> UiText.Resource(R.string.validation_password_too_short)
    ValidationError.TITLE_REQUIRED -> UiText.Resource(R.string.validation_title_required)
    ValidationError.TITLE_TOO_LONG -> UiText.Resource(R.string.validation_title_too_long)
    ValidationError.BODY_TOO_LONG -> UiText.Resource(R.string.validation_body_too_long)
}
