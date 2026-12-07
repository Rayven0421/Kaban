package com.aetherbyte.kaban.feature.budgets.editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.YearMonth

private val sampleCategories = listOf(
    Category("cat_food", "Food & Dining", CategoryKind.EXPENSE, -16737844, "restaurant", null, false, 0, 0L, 0L),
    Category("cat_transport", "Transport", CategoryKind.EXPENSE, -16737844, "directions_bus", null, false, 1, 0L, 0L)
)

private val createSampleState = BudgetEditorUiState(
    isEditMode = false,
    month = YearMonth.of(2026, 11),
    categories = sampleCategories,
    currency = SupportedCurrencies.default
)

private val editSampleState = BudgetEditorUiState(
    isEditMode = true,
    budgetId = "b_1",
    month = YearMonth.of(2026, 11),
    amountText = "5000.00",
    categories = sampleCategories,
    currency = SupportedCurrencies.default
)

@Preview(name = "Create Budget", widthDp = 360, heightDp = 800)
@Composable
private fun BudgetEditorCreatePreview() {
    KabanTheme {
        BudgetEditorContent(
            uiState = createSampleState,
            onClose = {},
            onScopeChange = {},
            onCategoryChange = {},
            onAmountChange = {},
            onPreviousApplyFromMonth = {},
            onNextApplyFromMonth = {},
            onSave = {},
            onEndBudget = {},
            onDeleteClick = {}
        )
    }
}

@Preview(name = "Edit Budget", widthDp = 360, heightDp = 800)
@Composable
private fun BudgetEditorEditPreview() {
    KabanTheme {
        BudgetEditorContent(
            uiState = editSampleState,
            onClose = {},
            onScopeChange = {},
            onCategoryChange = {},
            onAmountChange = {},
            onPreviousApplyFromMonth = {},
            onNextApplyFromMonth = {},
            onSave = {},
            onEndBudget = {},
            onDeleteClick = {}
        )
    }
}
