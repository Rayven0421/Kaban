package com.aetherbyte.kaban.feature.transactions

import com.aetherbyte.kaban.domain.model.TransactionItem
import java.time.LocalDate

sealed interface HistoryListItem {
    data class DayHeaderItem(val date: LocalDate) : HistoryListItem
    data class RowItem(val item: TransactionItem) : HistoryListItem
}
