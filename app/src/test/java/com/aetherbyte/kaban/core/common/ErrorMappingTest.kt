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
    }

    @Test
    fun explicitValidationErrorMappings() {
        assertEquals(R.string.validation_amount_required, (ValidationError.AMOUNT_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_amount_invalid_format, (ValidationError.AMOUNT_INVALID_FORMAT.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_date_required, (ValidationError.DATE_REQUIRED.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_description_too_long, (ValidationError.DESCRIPTION_TOO_LONG.toUiText() as UiText.Resource).id)
        assertEquals(R.string.validation_category_required, (ValidationError.CATEGORY_REQUIRED.toUiText() as UiText.Resource).id)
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
}
