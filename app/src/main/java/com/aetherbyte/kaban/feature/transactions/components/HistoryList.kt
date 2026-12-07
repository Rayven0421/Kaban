package com.aetherbyte.kaban.feature.transactions.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.DayHeader
import com.aetherbyte.kaban.core.designsystem.components.EmptyState
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.components.TransactionRow
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.feature.transactions.HistoryListItem

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryList(
    items: LazyPagingItems<HistoryListItem>,
    currency: CurrencyInfo,
    onTransactionClick: (String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    isFiltered: Boolean,
    onAddTransaction: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
    selectedId: String? = null,
    showSwipeToDismiss: Boolean = true,
    tableLayout: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(bottom = 80.dp)
) {
    val refreshState = items.loadState.refresh

    when {
        refreshState is LoadState.Loading && items.itemCount == 0 -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(6) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(24.dp)
                    )
                }
            }
        }
        refreshState is LoadState.Error && items.itemCount == 0 -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ErrorState(
                    message = stringResource(R.string.error_unknown),
                    onRetry = { items.retry() }
                )
            }
        }
        items.itemCount == 0 -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isFiltered) {
                    EmptyState(
                        icon = Icons.Outlined.FilterListOff,
                        title = stringResource(R.string.history_no_matches),
                        message = stringResource(R.string.history_no_matches_message),
                        actionLabel = stringResource(R.string.history_clear_filters),
                        onAction = onClearFilters
                    )
                } else {
                    EmptyState(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = stringResource(R.string.history_empty_title),
                        message = stringResource(R.string.history_empty_message),
                        actionLabel = stringResource(R.string.nav_add),
                        onAction = onAddTransaction
                    )
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = contentPadding
            ) {
                for (index in 0 until items.itemCount) {
                    val item = items[index] ?: continue
                    when (item) {
                        is HistoryListItem.DayHeaderItem -> {
                            stickyHeader(key = "header_${item.date}") {
                                DayHeader(date = item.date)
                            }
                        }
                        is HistoryListItem.RowItem -> {
                            val txItem = item.item
                            val txId = txItem.transaction.id
                            item(key = txId) {
                                if (showSwipeToDismiss) {
                                    val dismissState = rememberSwipeToDismissBoxState(
                                        confirmValueChange = { value ->
                                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                                onDeleteTransaction(txId)
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                    )

                                    SwipeToDismissBox(
                                        state = dismissState,
                                        enableDismissFromStartToEnd = false,
                                        backgroundContent = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(MaterialTheme.colorScheme.errorContainer)
                                                    .padding(horizontal = 20.dp),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = stringResource(R.string.action_delete),
                                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                        },
                                        content = {
                                            TransactionRow(
                                                item = txItem,
                                                currency = currency,
                                                onClick = { onTransactionClick(txId) },
                                                isSelected = selectedId == txId,
                                                tableLayout = tableLayout
                                            )
                                        }
                                    )
                                } else {
                                    TransactionRow(
                                        item = txItem,
                                        currency = currency,
                                        onClick = { onTransactionClick(txId) },
                                        isSelected = selectedId == txId,
                                        tableLayout = tableLayout
                                    )
                                }
                            }
                        }
                    }
                }

                when (items.loadState.append) {
                    is LoadState.Loading -> {
                        item(key = "append_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is LoadState.Error -> {
                        item(key = "append_error") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                KabanTextButton(
                                    text = stringResource(R.string.history_retry),
                                    onClick = { items.retry() },
                                    modifier = Modifier.testTag("history_retry")
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}
