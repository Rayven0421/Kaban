package com.aetherbyte.kaban.domain.model

data class TransactionFilter(
    val types: Set<TransactionType> = emptySet(),
    val categoryIds: Set<String> = emptySet(),
    val dateRange: DateRange? = null,
    val query: String = "",
    val minAmountMinor: Long? = null,
    val maxAmountMinor: Long? = null,
    val sort: SortOrder = SortOrder.DATE_DESC
)
