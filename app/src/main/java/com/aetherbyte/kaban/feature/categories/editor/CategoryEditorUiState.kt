package com.aetherbyte.kaban.feature.categories.editor

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette

data class CategoryEditorUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val notFound: Boolean = false,
    val name: String = "",
    val colorArgb: Int = ColorPalette.colors[0],
    val iconColorArgb: Int? = null,
    val isSeparateColors: Boolean = false,
    val iconKey: String = "category",
    val issue: ValidationIssue? = null,
    val generalError: UiText? = null,
    val isSaving: Boolean = false
)

sealed interface CategoryEditorEvent {
    data object Close : CategoryEditorEvent
}
