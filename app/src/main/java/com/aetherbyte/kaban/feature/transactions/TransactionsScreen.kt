package com.aetherbyte.kaban.feature.transactions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.feature.transactions.components.FilterPanel
import com.aetherbyte.kaban.feature.transactions.components.HistoryList
import com.aetherbyte.kaban.feature.transactions.components.HistorySummaryHeader
import com.aetherbyte.kaban.feature.transactions.components.SearchField
import com.aetherbyte.kaban.feature.transactions.components.TransactionDetailPane
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun TransactionsScreen(
    onNavigateToEditor: (String) -> Unit,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val items = viewModel.items.collectAsLazyPagingItems()
    val layout = rememberKabanLayout()
    var searchExpanded by remember { mutableStateOf(false) }

    val selectedItem = remember(uiState.selectedId, items) {
        val id = uiState.selectedId ?: return@remember null
        for (i in 0 until items.itemCount) {
            val item = items[i]
            if (item is HistoryListItem.RowItem && item.item.transaction.id == id) {
                return@remember item.item
            }
        }
        null
    }

    TransactionsContent(
        uiState = uiState,
        items = items,
        layout = layout,
        searchExpanded = searchExpanded,
        onSearchExpandToggle = { searchExpanded = !searchExpanded },
        onQueryChange = viewModel::onQueryChange,
        onTypeToggle = viewModel::onTypeToggle,
        onCategoryToggle = viewModel::onCategoryToggle,
        onMonthChange = viewModel::onMonthChange,
        onAllTimeToggle = viewModel::onAllTimeToggle,
        onSortChange = viewModel::onSortChange,
        onClearFilters = viewModel::onClearFilters,
        onTransactionClick = { id ->
            if (layout.useTwoPaneTransactions) {
                viewModel.onSelect(id)
            } else {
                onNavigateToEditor(id)
            }
        },
        onAddTransaction = onAddTransaction,
        onDeleteTransaction = viewModel::onDelete,
        onRetrySummary = viewModel::retrySummary,
        selectedItem = selectedItem,
        modifier = modifier
    )
}

@Composable
fun TransactionsContent(
    uiState: TransactionsUiState,
    items: LazyPagingItems<HistoryListItem>,
    layout: KabanLayout,
    searchExpanded: Boolean,
    onSearchExpandToggle: () -> Unit,
    onQueryChange: (String) -> Unit,
    onTypeToggle: (com.aetherbyte.kaban.domain.model.TransactionType) -> Unit,
    onCategoryToggle: (String) -> Unit,
    onMonthChange: (java.time.YearMonth) -> Unit,
    onAllTimeToggle: () -> Unit,
    onSortChange: (com.aetherbyte.kaban.domain.model.SortOrder) -> Unit,
    onClearFilters: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onAddTransaction: () -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onRetrySummary: () -> Unit,
    selectedItem: com.aetherbyte.kaban.domain.model.TransactionItem?,
    modifier: Modifier = Modifier,
    currency: CurrencyInfo = SupportedCurrencies.default
) {
    val showSearchAlways = layout.useTwoPaneTransactions || layout.widthClass == LayoutWidth.MEDIUM
    val bottomPadding = LocalChromeBottomPadding.current

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.nav_transactions),
            actions = {
                if (!showSearchAlways) {
                    IconButton(onClick = onSearchExpandToggle) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.history_search)
                        )
                    }
                }
            }
        )
        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp)
            ) {
                if (showSearchAlways || searchExpanded) {
                    SearchField(
                        query = uiState.filterState.query,
                        onQueryChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }

                FilterPanel(
                    filterState = uiState.filterState,
                    categories = uiState.categories,
                    isFiltered = uiState.isFiltered,
                    onTypeToggle = onTypeToggle,
                    onCategoryToggle = onCategoryToggle,
                    onMonthChange = onMonthChange,
                    onAllTimeToggle = onAllTimeToggle,
                    onSortChange = onSortChange,
                    onClearFilters = onClearFilters
                )

                HistorySummaryHeader(
                    summaryState = uiState.summary,
                    currency = currency,
                    onRetry = onRetrySummary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                if (layout.useTwoPaneTransactions) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        HistoryList(
                            items = items,
                            currency = currency,
                            onTransactionClick = onTransactionClick,
                            onDeleteTransaction = onDeleteTransaction,
                            isFiltered = uiState.isFiltered,
                            onAddTransaction = onAddTransaction,
                            onClearFilters = onClearFilters,
                            selectedId = uiState.selectedId,
                            showSwipeToDismiss = false,
                            tableLayout = true,
                            contentPadding = PaddingValues(bottom = bottomPadding),
                            modifier = Modifier.weight(1f)
                        )
                        TransactionDetailPane(
                            item = selectedItem,
                            currency = currency,
                            onEdit = onTransactionClick,
                            onDelete = onDeleteTransaction,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    HistoryList(
                        items = items,
                        currency = currency,
                        onTransactionClick = onTransactionClick,
                        onDeleteTransaction = onDeleteTransaction,
                        isFiltered = uiState.isFiltered,
                        onAddTransaction = onAddTransaction,
                        onClearFilters = onClearFilters,
                        selectedId = uiState.selectedId,
                        showSwipeToDismiss = true,
                        tableLayout = false,
                        contentPadding = PaddingValues(bottom = bottomPadding),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
