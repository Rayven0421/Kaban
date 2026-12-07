package com.aetherbyte.kaban.feature.budgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.EmptyState
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.MonthStepper
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.feature.budgets.components.BudgetCard
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding
import java.time.YearMonth

@Composable
fun BudgetsScreen(
    onNavigateToEditor: (budgetId: String?, month: YearMonth) -> Unit,
    onNavigateToTransactions: (categoryId: String?, month: YearMonth) -> Unit,
    viewModel: BudgetsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BudgetsScreenContent(
        uiState = uiState,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onRetry = viewModel::retry,
        onAddBudget = { onNavigateToEditor(null, uiState.month) },
        onNavigateToEditor = { budgetId -> onNavigateToEditor(budgetId, uiState.month) },
        onNavigateToTransactions = { categoryId -> onNavigateToTransactions(categoryId, uiState.month) }
    )
}

@Composable
fun BudgetsScreenContent(
    uiState: BudgetsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onRetry: () -> Unit,
    onAddBudget: () -> Unit,
    onNavigateToEditor: (budgetId: String?) -> Unit,
    onNavigateToTransactions: (categoryId: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.nav_budgets),
            actions = {
                IconButton(onClick = onAddBudget) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.budgets_add)
                    )
                }
            }
        )

        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                MonthStepper(
                    label = DateFormatter.formatMonth(uiState.month),
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    canGoNext = uiState.canGoNext,
                    modifier = Modifier.fillMaxWidth()
                )

                when (val contentState = uiState.content) {
                    is UiState.Loading -> {
                        BudgetsSkeleton()
                    }
                    is UiState.Empty, is UiState.Content -> {
                        val content = (contentState as? UiState.Content)?.data
                        if (contentState is UiState.Empty || content == null || (content.overall == null && content.categoryBudgets.isEmpty())) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = KabanTheme.spacing.xxxl),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyState(
                                    icon = Icons.Outlined.DonutLarge,
                                    title = stringResource(R.string.budgets_empty_title),
                                    message = stringResource(R.string.budgets_empty_message),
                                    actionLabel = stringResource(R.string.budgets_set_overall),
                                    onAction = { onNavigateToEditor(null) }
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(layout.cardGridColumns),
                                contentPadding = PaddingValues(bottom = bottomPadding),
                                horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
                                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item(span = { GridItemSpan(layout.cardGridColumns) }) {
                                    if (content.overall != null) {
                                        BudgetCard(
                                            progress = content.overall,
                                            currency = uiState.currency,
                                            onClick = { onNavigateToEditor(content.overall.budget.id) },
                                            onSpentClick = { onNavigateToTransactions(null) }
                                        )
                                    } else {
                                        SetOverallBudgetCard(
                                            onClick = { onNavigateToEditor(null) }
                                        )
                                    }
                                }

                                items(
                                    items = content.categoryBudgets,
                                    key = { it.budget.id }
                                ) { catProgress ->
                                    BudgetCard(
                                        progress = catProgress,
                                        currency = uiState.currency,
                                        onClick = { onNavigateToEditor(catProgress.budget.id) },
                                        onSpentClick = { onNavigateToTransactions(catProgress.budget.categoryId) }
                                    )
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = KabanTheme.spacing.xxxl),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorState(
                                message = contentState.message.asString(),
                                onRetry = onRetry
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetOverallBudgetCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KabanCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = KabanTheme.spacing.m)
            )
            Text(
                text = stringResource(R.string.budgets_set_overall),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BudgetsSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
        Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
    }
}
