package com.aetherbyte.kaban.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.MonthStepper
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.DashboardSummary
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.feature.dashboard.components.BalanceHeroCard
import com.aetherbyte.kaban.feature.dashboard.components.BudgetOverviewCard
import com.aetherbyte.kaban.feature.dashboard.components.CategoryDonutCard
import com.aetherbyte.kaban.feature.dashboard.components.DashboardSkeleton
import com.aetherbyte.kaban.feature.dashboard.components.RecentTransactionsCard
import com.aetherbyte.kaban.feature.dashboard.components.SpendingBarChartCard
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding
import java.time.YearMonth

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onRetry: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onCategoryClick: (String, YearMonth) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    DashboardContent(
        uiState = uiState,
        onPreviousMonth = onPreviousMonth,
        onNextMonth = onNextMonth,
        onRetry = onRetry,
        onTransactionClick = onTransactionClick,
        onViewAllTransactions = onViewAllTransactions,
        onOpenBudgets = onOpenBudgets,
        onCategoryClick = onCategoryClick,
        modifier = modifier
    )
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onRetry: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onCategoryClick: (String, YearMonth) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    val greetingText = when (uiState.greeting) {
        Greeting.MORNING -> stringResource(R.string.greeting_morning)
        Greeting.AFTERNOON -> stringResource(R.string.greeting_afternoon)
        Greeting.EVENING -> stringResource(R.string.greeting_evening)
    }

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(title = greetingText)
        ContentContainer(
            layout = layout
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                MonthStepper(
                    label = DateFormatter.formatMonth(uiState.month),
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    canGoNext = uiState.canGoNext,
                    modifier = Modifier.fillMaxWidth()
                )

                when (val summaryState = uiState.summary) {
                    is UiState.Loading -> {
                        DashboardSkeleton()
                    }
                    is UiState.Error -> {
                        ErrorState(
                            message = summaryState.message.asString(),
                            onRetry = onRetry
                        )
                    }
                    is UiState.Content -> {
                        val summary = summaryState.data
                        val currency = SupportedCurrencies.byCode(summary.currencyCode)

                        when (layout.widthClass) {
                            LayoutWidth.COMPACT -> {
                                CompactDashboardLayout(
                                    summary = summary,
                                    currency = currency,
                                    onTransactionClick = onTransactionClick,
                                    onViewAllTransactions = onViewAllTransactions,
                                    onOpenBudgets = onOpenBudgets,
                                    onCategoryClick = onCategoryClick
                                )
                            }
                            LayoutWidth.MEDIUM -> {
                                MediumDashboardLayout(
                                    summary = summary,
                                    currency = currency,
                                    onTransactionClick = onTransactionClick,
                                    onViewAllTransactions = onViewAllTransactions,
                                    onOpenBudgets = onOpenBudgets,
                                    onCategoryClick = onCategoryClick
                                )
                            }
                            LayoutWidth.EXPANDED -> {
                                ExpandedDashboardLayout(
                                    summary = summary,
                                    currency = currency,
                                    onTransactionClick = onTransactionClick,
                                    onViewAllTransactions = onViewAllTransactions,
                                    onOpenBudgets = onOpenBudgets,
                                    onCategoryClick = onCategoryClick
                                )
                            }
                        }
                    }
                    is UiState.Empty -> {}
                }
            }
        }
    }
}

@Composable
private fun CompactDashboardLayout(
    summary: DashboardSummary,
    currency: CurrencyInfo,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onCategoryClick: (String, YearMonth) -> Unit
) {
    val layout = rememberKabanLayout()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
    ) {
        BalanceHeroCard(
            availableBalanceMinor = summary.availableBalanceMinor,
            totalSavingsMinor = summary.totalSavingsMinor,
            currency = currency
        )

        BudgetOverviewCard(
            overallBudget = summary.overallBudget,
            topCategoryBudgets = summary.topCategoryBudgets,
            safeDailySpendMinor = summary.safeDailySpendMinor,
            currency = currency,
            onOpenBudgets = onOpenBudgets
        )

        SpendingBarChartCard(
            daily = summary.daily,
            month = summary.month,
            currency = currency
        )

        CategoryDonutCard(
            categoryBreakdown = summary.categoryBreakdown,
            currency = currency,
            onCategoryClick = { categoryId -> onCategoryClick(categoryId, summary.month) }
        )

        RecentTransactionsCard(
            recent = summary.recent,
            currency = currency,
            onTransactionClick = onTransactionClick,
            onViewAllTransactions = onViewAllTransactions
        )
    }
}

@Composable
private fun MediumDashboardLayout(
    summary: DashboardSummary,
    currency: CurrencyInfo,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onCategoryClick: (String, YearMonth) -> Unit
) {
    val layout = rememberKabanLayout()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                BalanceHeroCard(
                    availableBalanceMinor = summary.availableBalanceMinor,
                    totalSavingsMinor = summary.totalSavingsMinor,
                    currency = currency
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                BudgetOverviewCard(
                    overallBudget = summary.overallBudget,
                    topCategoryBudgets = summary.topCategoryBudgets,
                    safeDailySpendMinor = summary.safeDailySpendMinor,
                    currency = currency,
                    onOpenBudgets = onOpenBudgets
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                SpendingBarChartCard(
                    daily = summary.daily,
                    month = summary.month,
                    currency = currency
                )

                CategoryDonutCard(
                    categoryBreakdown = summary.categoryBreakdown,
                    currency = currency,
                    legendBeside = true,
                    onCategoryClick = { categoryId -> onCategoryClick(categoryId, summary.month) }
                )

                RecentTransactionsCard(
                    recent = summary.recent,
                    currency = currency,
                    onTransactionClick = onTransactionClick,
                    onViewAllTransactions = onViewAllTransactions
                )
            }
        }
    }
}

@Composable
private fun ExpandedDashboardLayout(
    summary: DashboardSummary,
    currency: CurrencyInfo,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onCategoryClick: (String, YearMonth) -> Unit
) {
    val layout = rememberKabanLayout()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                BalanceHeroCard(
                    availableBalanceMinor = summary.availableBalanceMinor,
                    totalSavingsMinor = summary.totalSavingsMinor,
                    currency = currency
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                BudgetOverviewCard(
                    overallBudget = summary.overallBudget,
                    topCategoryBudgets = summary.topCategoryBudgets,
                    safeDailySpendMinor = summary.safeDailySpendMinor,
                    currency = currency,
                    onOpenBudgets = onOpenBudgets
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                SpendingBarChartCard(
                    daily = summary.daily,
                    month = summary.month,
                    currency = currency
                )

                RecentTransactionsCard(
                    recent = summary.recent,
                    currency = currency,
                    onTransactionClick = onTransactionClick,
                    onViewAllTransactions = onViewAllTransactions
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("dashboard_side_column"),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                CategoryDonutCard(
                    categoryBreakdown = summary.categoryBreakdown,
                    currency = currency,
                    legendBeside = false,
                    onCategoryClick = { categoryId -> onCategoryClick(categoryId, summary.month) }
                )
            }
        }
    }
}
