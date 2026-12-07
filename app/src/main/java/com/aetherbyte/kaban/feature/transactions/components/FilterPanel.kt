package com.aetherbyte.kaban.feature.transactions.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.MonthStepper
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.SortOrder
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.feature.transactions.HistoryFilterState
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPanel(
    filterState: HistoryFilterState,
    categories: List<Category>,
    isFiltered: Boolean,
    onTypeToggle: (TransactionType) -> Unit,
    onCategoryToggle: (String) -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    onAllTimeToggle: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCategorySheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type Filter Chip
            Box {
                FilterChip(
                    selected = filterState.types.isNotEmpty(),
                    onClick = { showTypeMenu = true },
                    label = {
                        val labelText = when {
                            filterState.types.isEmpty() -> "Type: All"
                            filterState.types.size == 1 -> filterState.types.first().name.lowercase().replaceFirstChar { it.uppercase() }
                            else -> "Type (${filterState.types.size})"
                        }
                        Text(labelText)
                    },
                    trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = null) }
                )
                DropdownMenu(expanded = showTypeMenu, onDismissRequest = { showTypeMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_type_all)) },
                        onClick = {
                            if (filterState.types.isNotEmpty()) {
                                filterState.types.forEach { onTypeToggle(it) }
                            }
                            showTypeMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_type_income)) },
                        onClick = { onTypeToggle(TransactionType.INCOME); showTypeMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_type_expense)) },
                        onClick = { onTypeToggle(TransactionType.EXPENSE); showTypeMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_type_savings)) },
                        onClick = {
                            onTypeToggle(TransactionType.SAVINGS_DEPOSIT)
                            onTypeToggle(TransactionType.SAVINGS_WITHDRAWAL)
                            showTypeMenu = false
                        }
                    )
                }
            }

            // Categories Filter Chip
            FilterChip(
                selected = filterState.categoryIds.isNotEmpty(),
                onClick = { showCategorySheet = true },
                label = {
                    val labelText = if (filterState.categoryIds.isEmpty()) "Categories: All" else "Categories (${filterState.categoryIds.size})"
                    Text(labelText)
                },
                trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = null) }
            )

            // Month / All Time Chip
            val monthLabel = filterState.month?.let { DateFormatter.formatMonth(it) } ?: "All time"
            FilterChip(
                selected = filterState.month == null,
                onClick = onAllTimeToggle,
                label = { Text(monthLabel) }
            )

            // Sort Menu
            Box {
                val sortLabel = when (filterState.sort) {
                    SortOrder.DATE_DESC -> stringResource(R.string.filter_sort_newest)
                    SortOrder.DATE_ASC -> stringResource(R.string.filter_sort_oldest)
                    SortOrder.AMOUNT_DESC -> stringResource(R.string.filter_sort_highest)
                    SortOrder.AMOUNT_ASC -> stringResource(R.string.filter_sort_lowest)
                }
                FilterChip(
                    selected = filterState.sort != SortOrder.DATE_DESC,
                    onClick = { showSortMenu = true },
                    label = {
                        Text(stringResource(R.string.filter_sort_label, sortLabel))
                    },
                    trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = null) }
                )
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_sort_newest)) },
                        onClick = { onSortChange(SortOrder.DATE_DESC); showSortMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_sort_oldest)) },
                        onClick = { onSortChange(SortOrder.DATE_ASC); showSortMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_sort_highest)) },
                        onClick = { onSortChange(SortOrder.AMOUNT_DESC); showSortMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_sort_lowest)) },
                        onClick = { onSortChange(SortOrder.AMOUNT_ASC); showSortMenu = false }
                    )
                }
            }

            if (isFiltered) {
                TextButton(onClick = onClearFilters) {
                    Text(stringResource(R.string.history_clear_filters))
                }
            }
        }

        // Month Stepper if month != null
        if (filterState.month != null) {
            val currentMonth = YearMonth.now(java.time.Clock.systemDefaultZone())
            val canGoNext = filterState.month.isBefore(currentMonth)
            MonthStepper(
                label = DateFormatter.formatMonth(filterState.month),
                onPrevious = { onMonthChange(filterState.month.minusMonths(1)) },
                onNext = { if (canGoNext) onMonthChange(filterState.month.plusMonths(1)) },
                canGoNext = canGoNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }

    if (showCategorySheet) {
        ModalBottomSheet(onDismissRequest = { showCategorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.filter_select_categories), style = MaterialTheme.typography.titleLarge)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = category.id in filterState.categoryIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category.name)
                            FilterChip(
                                selected = isSelected,
                                onClick = { onCategoryToggle(category.id) },
                                label = { Text(if (isSelected) stringResource(R.string.filter_selected) else stringResource(R.string.filter_select)) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null) }
                                } else null
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = {
                        filterState.categoryIds.forEach { onCategoryToggle(it) }
                    }) {
                        Text(stringResource(R.string.filter_clear))
                    }
                    TextButton(onClick = { showCategorySheet = false }) {
                        Text(stringResource(R.string.filter_apply))
                    }
                }
            }
        }
    }
}
