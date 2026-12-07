package com.aetherbyte.kaban.feature.savings.detail

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies

data class GoalDetailUiState(
    val isLoading: Boolean = true,
    val notFound: Boolean = false,
    val goalProgress: GoalProgress? = null,
    val transactions: List<TransactionItem> = emptyList(),
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val generalError: UiText? = null,
)
