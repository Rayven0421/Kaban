package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.JournalInput
import javax.inject.Inject

class JournalValidator @Inject constructor() {
    fun validate(input: JournalInput): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val trimmedTitle = input.title.trim()
        if (trimmedTitle.isEmpty()) {
            issues.add(ValidationIssue(ValidationField.TITLE, ValidationError.TITLE_REQUIRED))
        } else if (trimmedTitle.length > ValidationLimits.JOURNAL_TITLE_MAX) {
            issues.add(ValidationIssue(ValidationField.TITLE, ValidationError.TITLE_TOO_LONG))
        }

        if (input.body.length > ValidationLimits.JOURNAL_BODY_MAX) {
            issues.add(ValidationIssue(ValidationField.BODY, ValidationError.BODY_TOO_LONG))
        }

        return issues
    }
}
