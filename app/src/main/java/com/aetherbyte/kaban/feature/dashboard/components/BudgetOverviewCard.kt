package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.BudgetMeter
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.meterStateFor
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun BudgetOverviewCard(
    overallBudget: BudgetProgress?,
    topCategoryBudgets: List<BudgetProgress>,
    safeDailySpendMinor: Long?,
    currency: CurrencyInfo,
    onOpenBudgets: () -> Unit,
    modifier: Modifier = Modifier
) {
    KabanCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenBudgets)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Text(
                text = stringResource(R.string.dashboard_budget_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (overallBudget == null && topCategoryBudgets.isEmpty()) {
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                Text(
                    text = stringResource(R.string.dashboard_budget_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                KabanSecondaryButton(
                    text = stringResource(R.string.dashboard_budget_set),
                    onClick = onOpenBudgets,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                if (overallBudget != null) {
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                    val state = meterStateFor(overallBudget.fractionUsed)
                    val overallSpentText = stringResource(
                        R.string.budget_spent_of,
                        MoneyFormatter.format(overallBudget.spentMinor, currency),
                        MoneyFormatter.format(overallBudget.budget.amountMinor, currency)
                    )
                    BudgetMeter(
                        fractionUsed = overallBudget.fractionUsed,
                        elapsedFraction = overallBudget.elapsedFraction,
                        state = state,
                        description = overallSpentText
                    )
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = overallSpentText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.budget_left, MoneyFormatter.format(overallBudget.remainingMinor, currency)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (safeDailySpendMinor != null) {
                        Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                        Text(
                            text = stringResource(R.string.dashboard_safe_spend, MoneyFormatter.format(safeDailySpendMinor, currency)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                topCategoryBudgets.take(3).forEach { catProgress ->
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = catProgress.categoryName ?: "",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.budget_percent, (catProgress.fractionUsed * 100).toInt()),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                    val catState = meterStateFor(catProgress.fractionUsed)
                    val catText = stringResource(
                        R.string.budget_spent_of,
                        MoneyFormatter.format(catProgress.spentMinor, currency),
                        MoneyFormatter.format(catProgress.budget.amountMinor, currency)
                    )
                    BudgetMeter(
                        fractionUsed = catProgress.fractionUsed,
                        elapsedFraction = catProgress.elapsedFraction,
                        state = catState,
                        description = "${catProgress.categoryName ?: ""} $catText"
                    )
                }
            }
        }
    }
}
