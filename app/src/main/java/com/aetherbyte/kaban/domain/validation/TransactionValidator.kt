package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import java.time.LocalDate
import javax.inject.Inject

class TransactionValidator @Inject constructor() {
    fun validate(
        input: TransactionInput,
        today: LocalDate,
        currency: CurrencyInfo,
        categoryKind: CategoryKind?
    ): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()

        // 1. AMOUNT
        if (input.amountMinor == null) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_REQUIRED))
        } else if (input.amountMinor <= 0L) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_NOT_POSITIVE))
        } else if (input.amountMinor > ValidationLimits.maxAmountMinor(currency)) {
            issues.add(ValidationIssue(ValidationField.AMOUNT, ValidationError.AMOUNT_TOO_LARGE))
        }

        // 2. DATE
        if (input.date == null) {
            issues.add(ValidationIssue(ValidationField.DATE, ValidationError.DATE_REQUIRED))
        } else if (input.date.isAfter(today)) {
            issues.add(ValidationIssue(ValidationField.DATE, ValidationError.DATE_IN_FUTURE))
        }

        // 3. CATEGORY
        when (input.type) {
            TransactionType.INCOME -> {
                if (input.categoryId == null) {
                    issues.add(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_REQUIRED))
                } else if (categoryKind != null && categoryKind != CategoryKind.INCOME) {
                    issues.add(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_KIND_MISMATCH))
                }
            }
            TransactionType.EXPENSE -> {
                if (input.categoryId == null) {
                    issues.add(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_REQUIRED))
                } else if (categoryKind != null && categoryKind != CategoryKind.EXPENSE) {
                    issues.add(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_KIND_MISMATCH))
                }
            }
            TransactionType.SAVINGS_DEPOSIT, TransactionType.SAVINGS_WITHDRAWAL -> {
                if (input.categoryId != null) {
                    issues.add(ValidationIssue(ValidationField.CATEGORY, ValidationError.CATEGORY_NOT_ALLOWED))
                }
            }
        }

        // 4. GOAL
        when (input.type) {
            TransactionType.SAVINGS_DEPOSIT, TransactionType.SAVINGS_WITHDRAWAL -> {
                if (input.goalId == null) {
                    issues.add(ValidationIssue(ValidationField.GOAL, ValidationError.GOAL_REQUIRED))
                }
            }
            TransactionType.INCOME, TransactionType.EXPENSE -> {
                if (input.goalId != null) {
                    issues.add(ValidationIssue(ValidationField.GOAL, ValidationError.GOAL_NOT_ALLOWED))
                }
            }
        }

        // 5. DESCRIPTION
        val trimmedDesc = input.description.trim()
        if (trimmedDesc.length > ValidationLimits.DESCRIPTION_MAX) {
            issues.add(ValidationIssue(ValidationField.DESCRIPTION, ValidationError.DESCRIPTION_TOO_LONG))
        }

        // 6. NOTE
        if (input.note != null) {
            val trimmedNote = input.note.trim()
            if (trimmedNote.length > ValidationLimits.NOTE_MAX) {
                issues.add(ValidationIssue(ValidationField.NOTE, ValidationError.NOTE_TOO_LONG))
            }
        }

        return issues
    }
}
