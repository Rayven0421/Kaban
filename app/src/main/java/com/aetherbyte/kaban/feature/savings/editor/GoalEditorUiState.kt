package com.aetherbyte.kaban.feature.savings.editor

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

sealed interface GoalEditorEvent {
    object Close : GoalEditorEvent
}

data class GoalEditorUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val notFound: Boolean = false,
    val name: String = "",
    val targetAmountText: String = "",
    val targetDate: LocalDate? = null,
    val description: String = "",
    val colorArgb: Int = ColorPalette.colors[0],
    val iconColorArgb: Int? = null,
    val isSeparateColors: Boolean = false,
    val iconKey: String = "savings",
    val issues: List<ValidationIssue> = emptyList(),
    val isSaving: Boolean = false,
    val generalError: UiText? = null,
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val hasUnsavedChanges: Boolean = false,
)
