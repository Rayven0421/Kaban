package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.charts.BarChart
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.SegmentOption
import com.aetherbyte.kaban.core.designsystem.components.SegmentedTypeSelector
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.feature.dashboard.ChartMode
import com.aetherbyte.kaban.feature.dashboard.SpendingChartState
import java.time.LocalDate

@Composable
fun SpendingBarChartCard(
    chartState: SpendingChartState,
    currency: CurrencyInfo,
    today: LocalDate,
    onChartModeChange: (ChartMode) -> Unit,
    onPreviousWindow: () -> Unit,
    onNextWindow: () -> Unit,
    onSelectDate: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    val modeOptions = listOf(
        SegmentOption(ChartMode.WEEK, stringResource(R.string.chart_mode_week)),
        SegmentOption(ChartMode.MONTH, stringResource(R.string.chart_mode_month))
    )

    KabanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.dashboard_chart_spending),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(modifier = Modifier.width(160.dp)) {
                    SegmentedTypeSelector(
                        options = modeOptions,
                        selected = chartState.mode,
                        onSelect = onChartModeChange
                    )
                }
            }

            if (chartState.mode == ChartMode.WEEK) {
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousWindow) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.month_stepper_previous)
                        )
                    }

                    val rangeText = stringResource(
                        R.string.chart_range_label,
                        DateFormatter.formatDayMonth(chartState.range.start),
                        DateFormatter.formatDayMonth(chartState.range.end)
                    )

                    Text(
                        text = rangeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = onNextWindow,
                        enabled = chartState.canGoNext
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.month_stepper_next)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            if (chartState.selectedDate == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KabanTheme.spacing.s),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val summary = chartState.summary
                    SummaryChip(text = stringResource(R.string.chart_total, MoneyFormatter.formatCompact(summary.total, currency)))
                    SummaryChip(text = stringResource(R.string.chart_avg, MoneyFormatter.formatCompact(summary.average, currency)))

                    summary.peak?.let { peak ->
                        val peakDateStr = DateFormatter.formatDay(peak.date)
                        val peakAmountStr = MoneyFormatter.formatCompact(peak.amountMinor, currency)
                        SummaryChip(text = stringResource(R.string.chart_peak, "$peakDateStr $peakAmountStr"))
                    }
                }
            } else {
                val selectedDate = chartState.selectedDate
                val selectedBar = chartState.bars.find { it.date == selectedDate }
                val amount = selectedBar?.amountMinor ?: 0L
                val total = chartState.summary.total

                val detailText = if (total > 0L) {
                    val percent = (((amount * 100L) + (total / 2L)) / total).toInt()
                    stringResource(
                        R.string.chart_selected_detail,
                        DateFormatter.formatDay(selectedDate),
                        MoneyFormatter.format(amount, currency),
                        percent
                    )
                } else {
                    "${DateFormatter.formatDay(selectedDate)} · ${MoneyFormatter.format(amount, currency)}"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    KabanTextButton(
                        text = stringResource(R.string.chart_clear),
                        onClick = { onSelectDate(null) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

            BarChart(
                chartState = chartState,
                currency = currency,
                today = today,
                onSelectDate = onSelectDate,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SummaryChip(text: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
