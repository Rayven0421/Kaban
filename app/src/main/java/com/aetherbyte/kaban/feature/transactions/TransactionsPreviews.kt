package com.aetherbyte.kaban.feature.transactions

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

private val mockItems = listOf<HistoryListItem>(
    HistoryListItem.DayHeaderItem(LocalDate.of(2026, 11, 20)),
    HistoryListItem.RowItem(
        TransactionItem(
            transaction = Transaction(
                id = "tx_1",
                type = TransactionType.EXPENSE,
                amountMinor = 8000,
                occurredOn = LocalDate.of(2026, 11, 20),
                categoryId = "cat_expense_transport",
                description = "Bus fare",
                createdAt = 0L,
                updatedAt = 0L
            ),
            categoryName = "Transport",
            categoryColorArgb = -16711681,
            categoryIconKey = "directions_bus"
        )
    )
)

@Preview(name = "Transactions Content Light", showBackground = true)
@Composable
fun TransactionsContentLightPreview() {
    KabanTheme {
        Surface {
            val pagingItems = flowOf(PagingData.from(mockItems)).collectAsLazyPagingItems()
            TransactionsContent(
                uiState = TransactionsUiState(
                    summary = UiState.Content(
                        HistorySummary(
                            count = 1,
                            incomeMinor = 0,
                            expenseMinor = 8000
                        )
                    )
                ),
                items = pagingItems,
                layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM),
                searchExpanded = false,
                onSearchExpandToggle = {},
                onQueryChange = {},
                onTypeToggle = {},
                onCategoryToggle = {},
                onMonthChange = {},
                onAllTimeToggle = {},
                onSortChange = {},
                onClearFilters = {},
                onTransactionClick = {},
                onAddTransaction = {},
                onDeleteTransaction = {},
                onRetrySummary = {},
                selectedItem = null,
                currency = SupportedCurrencies.default,
                modifier = Modifier.background(MaterialTheme.colorScheme.background)
            )
        }
    }
}

@Preview(name = "Transactions Content Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun TransactionsContentDarkPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Surface {
            val pagingItems = flowOf(PagingData.from(mockItems)).collectAsLazyPagingItems()
            TransactionsContent(
                uiState = TransactionsUiState(
                    summary = UiState.Content(
                        HistorySummary(
                            count = 1,
                            incomeMinor = 0,
                            expenseMinor = 8000
                        )
                    )
                ),
                items = pagingItems,
                layout = KabanLayout(LayoutWidth.COMPACT, LayoutHeight.MEDIUM),
                searchExpanded = false,
                onSearchExpandToggle = {},
                onQueryChange = {},
                onTypeToggle = {},
                onCategoryToggle = {},
                onMonthChange = {},
                onAllTimeToggle = {},
                onSortChange = {},
                onClearFilters = {},
                onTransactionClick = {},
                onAddTransaction = {},
                onDeleteTransaction = {},
                onRetrySummary = {},
                selectedItem = null,
                currency = SupportedCurrencies.default,
                modifier = Modifier.background(MaterialTheme.colorScheme.background)
            )
        }
    }
}
