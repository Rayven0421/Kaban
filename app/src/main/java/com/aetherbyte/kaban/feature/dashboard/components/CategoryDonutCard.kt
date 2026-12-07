package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.charts.DonutChart
import com.aetherbyte.kaban.core.designsystem.charts.DonutLegend
import com.aetherbyte.kaban.core.designsystem.charts.buildDonutSlices
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun CategoryDonutCard(
    categoryBreakdown: List<CategoryTotal>,
    currency: CurrencyInfo,
    legendBeside: Boolean = false,
    onCategoryClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val totalExpenseMinor = categoryBreakdown.sumOf { it.amountMinor }
    val otherLabel = stringResource(R.string.chart_other)
    val slices = buildDonutSlices(totalExpenseMinor, categoryBreakdown, otherLabel)

    KabanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Text(
                text = stringResource(R.string.dashboard_chart_categories),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

            if (categoryBreakdown.isEmpty()) {
                Text(
                    text = stringResource(R.string.chart_bar_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                if (legendBeside) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DonutChart(
                            slices = slices,
                            centerLabel = MoneyFormatter.formatCompact(totalExpenseMinor, currency),
                            currency = currency,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(KabanTheme.spacing.m))
                        DonutLegend(
                            slices = slices,
                            currency = currency,
                            onCategoryClick = onCategoryClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    DonutChart(
                        slices = slices,
                        centerLabel = MoneyFormatter.formatCompact(totalExpenseMinor, currency),
                        currency = currency,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                    DonutLegend(
                        slices = slices,
                        currency = currency,
                        onCategoryClick = onCategoryClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
