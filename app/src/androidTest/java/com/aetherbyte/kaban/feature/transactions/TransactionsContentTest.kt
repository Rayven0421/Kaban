package com.aetherbyte.kaban.feature.transactions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class TransactionsContentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyState_noTransactionsYet_isDisplayed() {
        composeTestRule.setContent {
            KabanTheme {
                val pagingItems = flowOf(PagingData.empty<HistoryListItem>()).collectAsLazyPagingItems()
                TransactionsContent(
                    uiState = TransactionsUiState(
                        summary = UiState.Content(com.aetherbyte.kaban.domain.model.HistorySummary(0, 0, 0)),
                        isFiltered = false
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
                    currency = SupportedCurrencies.default
                )
            }
        }

        composeTestRule.onNodeWithText("No transactions yet").assertIsDisplayed()
    }

    @Test
    fun emptyState_noMatches_isDisplayed() {
        composeTestRule.setContent {
            KabanTheme {
                val pagingItems = flowOf(PagingData.empty<HistoryListItem>()).collectAsLazyPagingItems()
                TransactionsContent(
                    uiState = TransactionsUiState(
                        summary = UiState.Content(com.aetherbyte.kaban.domain.model.HistorySummary(0, 0, 0)),
                        isFiltered = true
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
                    currency = SupportedCurrencies.default
                )
            }
        }

        composeTestRule.onNodeWithText("No matches").assertIsDisplayed()
    }
}
