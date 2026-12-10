package com.aetherbyte.kaban.core.common

enum class ValidationField {
    AMOUNT,
    DATE,
    DESCRIPTION,
    NOTE,
    CATEGORY,
    GOAL,
    NAME,
    TARGET_AMOUNT,
    TARGET_DATE,
    PERIOD,
    EMAIL,
    PASSWORD,
    TITLE,
    BODY
}

enum class ValidationError {
    AMOUNT_REQUIRED,
    AMOUNT_INVALID_FORMAT,
    AMOUNT_NOT_POSITIVE,
    AMOUNT_TOO_MANY_DECIMALS,
    AMOUNT_TOO_LARGE,
    DATE_REQUIRED,
    DATE_IN_FUTURE,
    DESCRIPTION_TOO_LONG,
    NOTE_TOO_LONG,
    CATEGORY_REQUIRED,
    CATEGORY_KIND_MISMATCH,
    CATEGORY_NOT_ALLOWED,
    GOAL_REQUIRED,
    GOAL_NOT_ALLOWED,
    NAME_REQUIRED,
    NAME_TOO_LONG,
    NAME_DUPLICATE,
    TARGET_DATE_NOT_FUTURE,
    PERIOD_REQUIRED,
    PERIOD_INVALID,
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    PASSWORD_REQUIRED,
    PASSWORD_TOO_SHORT,
    TITLE_REQUIRED,
    TITLE_TOO_LONG,
    BODY_TOO_LONG
}

enum class ConflictReason {
    INSUFFICIENT_SAVED,
    CATEGORY_IN_USE,
    CATEGORY_PROTECTED,
    LAST_ACTIVE_CATEGORY,
    BUDGET_OVERLAP,
    BACKUP_INVALID,
    BACKUP_UNSUPPORTED_VERSION,
    SIGNED_IN_BLOCKED,
    NOT_SIGNED_IN,
    OFFLINE,
    CURRENCY_MISMATCH,
    CLOUD_UNAVAILABLE
}

enum class AuthErrorReason {
    INVALID_CREDENTIALS,
    INVALID_EMAIL,
    WEAK_PASSWORD,
    EMAIL_IN_USE,
    USER_NOT_FOUND,
    ACCOUNT_DISABLED,
    ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL,
    TOO_MANY_REQUESTS,
    REQUIRES_RECENT_LOGIN,
    NETWORK,
    CANCELLED,
    UNKNOWN
}

data class ValidationIssue(
    val field: ValidationField,
    val error: ValidationError
)

sealed interface AppError {
    data class Validation(val issues: List<ValidationIssue>) : AppError
    data object NotFound : AppError
    data class Conflict(val reason: ConflictReason) : AppError
    data class Auth(val reason: AuthErrorReason) : AppError
    data object Storage : AppError
    data object Unknown : AppError
}
