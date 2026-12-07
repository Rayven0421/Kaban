package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import java.time.LocalDate
import javax.inject.Inject

class GoalValidator @Inject constructor() {
    fun validate(input: GoalInput, today: LocalDate, currency: CurrencyInfo): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()

        // 1. NAME
        val trimmedName = input.name.trim()
        if (trimmedName.isEmpty()) {
            issues.add(ValidationIssue(ValidationField.NAME, ValidationError.NAME_REQUIRED))
        } else if (trimmedName.length > ValidationLimits.GOAL_NAME_MAX) {
            issues.add(ValidationIssue(ValidationField.NAME, ValidationError.NAME_TOO_LONG))
        }

        // 2. TARGET AMOUNT
        if (input.targetAmountMinor == null) {
            issues.add(ValidationIssue(ValidationField.TARGET_AMOUNT, ValidationError.AMOUNT_REQUIRED))
        } else if (input.targetAmountMinor <= 0L) {
            issues.add(ValidationIssue(ValidationField.TARGET_AMOUNT, ValidationError.AMOUNT_NOT_POSITIVE))
        } else if (input.targetAmountMinor > ValidationLimits.maxAmountMinor(currency)) {
            issues.add(ValidationIssue(ValidationField.TARGET_AMOUNT, ValidationError.AMOUNT_TOO_LARGE))
        }

        // 3. TARGET DATE
        if (input.targetDate != null) {
            if (!input.targetDate.isAfter(today)) {
                issues.add(ValidationIssue(ValidationField.TARGET_DATE, ValidationError.TARGET_DATE_NOT_FUTURE))
            }
        }

        // 4. DESCRIPTION
        if (input.description != null) {
            val trimmedDesc = input.description.trim()
            if (trimmedDesc.length > ValidationLimits.GOAL_DESCRIPTION_MAX) {
                issues.add(ValidationIssue(ValidationField.DESCRIPTION, ValidationError.DESCRIPTION_TOO_LONG))
            }
        }

        return issues
    }
}
