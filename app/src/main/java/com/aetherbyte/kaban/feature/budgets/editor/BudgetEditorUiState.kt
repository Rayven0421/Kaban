package com.aetherbyte.kaban.feature.budgets.editor

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.YearMonth

data class BudgetEditorUiState(
    val isEditMode: Boolean = false,
    val budgetId: String? = null,
    val month: YearMonth = YearMonth.now(),
    val isOverall: Boolean = true,
    val selectedCategoryId: String? = null,
    val amountText: String = "",
    val applyFromMonth: YearMonth = YearMonth.now(),
    val budgetStartMonth: YearMonth = YearMonth.now(),
    val categories: List<Category> = emptyList(),
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val amountIssue: UiText? = null,
    val generalError: UiText? = null,
    val showOverlapBanner: Boolean = false,
    val showDeleteConfirmDialog: Boolean = false,
    val dismissed: Boolean = false
)
