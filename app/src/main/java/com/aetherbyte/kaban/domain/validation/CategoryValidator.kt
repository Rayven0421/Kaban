package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.CategoryInput
import javax.inject.Inject

class CategoryValidator @Inject constructor() {
    fun validate(input: CategoryInput): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val trimmedName = input.name.trim()
        if (trimmedName.isEmpty()) {
            issues.add(ValidationIssue(ValidationField.NAME, ValidationError.NAME_REQUIRED))
        } else if (trimmedName.length > ValidationLimits.CATEGORY_NAME_MAX) {
            issues.add(ValidationIssue(ValidationField.NAME, ValidationError.NAME_TOO_LONG))
        }
        return issues
    }
}
