package com.aetherbyte.kaban.feature.transactions

import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.domain.calc.PeriodResolver
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.SortOrder
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionType
import java.time.YearMonth

data class HistoryFilterState(
    val types: Set<TransactionType> = emptySet(),
    val categoryIds: Set<String> = emptySet(),
    val month: YearMonth? = null,
    val query: String = "",
    val sort: SortOrder = SortOrder.DATE_DESC
) {
    fun toFilter(): TransactionFilter = TransactionFilter(
        types = types,
        categoryIds = categoryIds,
        dateRange = month?.let { PeriodResolver.monthRange(it) },
        query = query,
        minAmountMinor = null,
        maxAmountMinor = null,
        sort = sort
    )
}

data class TransactionsUiState(
    val filterState: HistoryFilterState = HistoryFilterState(),
    val summary: UiState<HistorySummary> = UiState.Loading,
    val categories: List<Category> = emptyList(),
    val selectedId: String? = null,
    val isFiltered: Boolean = false
)
