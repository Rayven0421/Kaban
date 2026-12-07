package com.aetherbyte.kaban.feature.savings

import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies

data class SavingsUiState(
    val showArchived: Boolean = false,
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val goals: UiState<List<GoalProgress>> = UiState.Loading
)
