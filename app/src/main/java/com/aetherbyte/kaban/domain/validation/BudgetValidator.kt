package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import javax.inject.Inject

class BudgetValidator @Inject constructor() {
    fun validate(input: BudgetInput, currency: CurrencyInfo): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()

        // 1. AMOUNT
        if (input.amountMinor == null) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED))
        } else if (input.amountMinor <= 0L) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_NOT_POSITIVE))
        } else if (input.amountMinor > ValidationLimits.maxAmountMinor(currency)) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_TOO_LARGE))
        }

        // 2. PERIOD
        if (input.periodType == BudgetPeriodType.CUSTOM) {
            if (input.startDate == null || input.endDate == null) {
                issues.add(ValidationIssue(ValidationField.PERIOD, ValidationError.PERIOD_REQUIRED))
            } else if (input.endDate.isBefore(input.startDate)) {
                issues.add(ValidationIssue(ValidationField.PERIOD, ValidationError.PERIOD_INVALID))
            }
        }

        return issues
    }
}
