package com.aetherbyte.kaban.feature.budgets

import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.YearMonth

data class BudgetsContent(
    val overall: BudgetProgress? = null,
    val categoryBudgets: List<BudgetProgress> = emptyList()
)

data class BudgetsUiState(
    val month: YearMonth = YearMonth.now(),
    val canGoNext: Boolean = false,
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val content: UiState<BudgetsContent> = UiState.Loading
)
