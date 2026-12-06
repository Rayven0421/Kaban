package com.aetherbyte.kaban.core.common

import com.aetherbyte.kaban.R

fun AppError.toUiText(): UiText = when (this) {
    is AppError.Storage -> UiText.Resource(R.string.error_storage)
    is AppError.Unknown -> UiText.Resource(R.string.error_unknown)
    is AppError.NotFound -> UiText.Resource(R.string.error_not_found)
    is AppError.Conflict -> reason.toUiText()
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
}
