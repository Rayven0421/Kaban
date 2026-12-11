package com.aetherbyte.kaban.feature.savings.editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.designsystem.components.ColorPalette
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

@Preview(name = "Create Mode", widthDp = 360, heightDp = 800)
@Composable
private fun GoalEditorCreatePreview() {
    KabanTheme {
        GoalEditorContent(
            uiState = GoalEditorUiState(
                isEditMode = false,
                currency = SupportedCurrencies.default,
                colorArgb = ColorPalette.colors[0],
                iconKey = "savings",
            ),
            onClose = {},
            onNameChange = {},
            onTargetAmountChange = {},
            onTargetDateChange = {},
            onDescriptionChange = {},
            onColorSelect = {},
            onIconColorSelect = {},
            onSeparateColorsToggle = {},
            onIconSelect = {},
            onSave = {},
        )
    }
}

@Preview(name = "Edit Mode", widthDp = 360, heightDp = 800)
@Composable
private fun GoalEditorEditPreview() {
    KabanTheme {
        GoalEditorContent(
            uiState = GoalEditorUiState(
                isEditMode = true,
                name = "Laptop",
                targetAmountText = "40000.00",
                targetDate = LocalDate.of(2027, 6, 30),
                description = "New work computer",
                colorArgb = ColorPalette.colors[1],
                iconKey = "laptop",
                currency = SupportedCurrencies.default,
            ),
            onClose = {},
            onNameChange = {},
            onTargetAmountChange = {},
            onTargetDateChange = {},
            onDescriptionChange = {},
            onColorSelect = {},
            onIconColorSelect = {},
            onSeparateColorsToggle = {},
            onIconSelect = {},
            onSave = {},
        )
    }
}

@Preview(name = "Expanded", widthDp = 1280, heightDp = 800)
@Composable
private fun GoalEditorExpandedPreview() {
    KabanTheme {
        GoalEditorContent(
            uiState = GoalEditorUiState(
                isEditMode = false,
                currency = SupportedCurrencies.default,
            ),
            onClose = {},
            onNameChange = {},
            onTargetAmountChange = {},
            onTargetDateChange = {},
            onDescriptionChange = {},
            onColorSelect = {},
            onIconColorSelect = {},
            onSeparateColorsToggle = {},
            onIconSelect = {},
            onSave = {},
        )
    }
}
