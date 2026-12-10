package com.aetherbyte.kaban.core.designsystem.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.feature.dashboard.ChartMode
import com.aetherbyte.kaban.feature.dashboard.DailyBar
import com.aetherbyte.kaban.feature.dashboard.SpendingChartState
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun BarChart(
    chartState: SpendingChartState,
    currency: CurrencyInfo,
    today: LocalDate,
    onSelectDate: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val dropAmountLabels = fontScale > 1.3f

    val maxAmount = chartState.bars.maxOfOrNull { it.amountMinor } ?: 0L
    val niceMax = ChartMath.niceMax(maxAmount)
    val ticks = ChartMath.axisTicks(maxAmount)

    val summaryDesc = if (chartState.summary.total == 0L) {
        stringResource(R.string.chart_empty)
    } else {
        stringResource(
            R.string.chart_bar_description,
            MoneyFormatter.format(chartState.summary.total, currency),
            chartState.summary.peak?.date?.let { DateFormatter.formatFull(it) } ?: "",
            MoneyFormatter.format(chartState.summary.peak?.amountMinor ?: 0L, currency)
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .semantics { contentDescription = summaryDesc },
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Bottom
        ) {
            YAxisLabels(
                ticks = ticks,
                currency = currency,
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .padding(bottom = 36.dp, top = 20.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (chartState.mode == ChartMode.WEEK) {
                    WeekBarChart(
                        chartState = chartState,
                        niceMax = niceMax,
                        currency = currency,
                        today = today,
                        dropAmountLabels = dropAmountLabels,
                        onSelectDate = onSelectDate,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MonthBarChart(
                        chartState = chartState,
                        niceMax = niceMax,
                        currency = currency,
                        today = today,
                        dropAmountLabels = dropAmountLabels,
                        onSelectDate = onSelectDate,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (chartState.summary.total == 0L) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 36.dp, top = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.chart_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YAxisLabels(
    ticks: List<Long>,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = MoneyFormatter.formatCompact(ticks[2], currency),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = MoneyFormatter.formatCompact(ticks[1], currency),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = MoneyFormatter.formatCompact(ticks[0], currency),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WeekBarChart(
    chartState: SpendingChartState,
    niceMax: Long,
    currency: CurrencyInfo,
    today: LocalDate,
    dropAmountLabels: Boolean,
    onSelectDate: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    val bars = chartState.bars
    var chartWidthPx by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .onGloballyPositioned { chartWidthPx = it.size.width.toFloat() }
            .pointerInput(bars, chartState.selectedDate) {
                detectTapGestures { offset ->
                    if (bars.isNotEmpty() && chartWidthPx > 0f) {
                        val colWidth = chartWidthPx / bars.size
                        val index = (offset.x / colWidth).toInt().coerceIn(0, bars.lastIndex)
                        val clickedBar = bars[index]
                        val newSelected = if (chartState.selectedDate == clickedBar.date) null else clickedBar.date
                        onSelectDate(newSelected)
                    }
                }
            }
    ) {
        Gridlines(modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 36.dp, top = 20.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bars.forEach { bar ->
                val isSelected = chartState.selectedDate == bar.date
                val isToday = bar.date == today
                val isZero = bar.amountMinor == 0L

                BarColumn(
                    bar = bar,
                    niceMax = niceMax,
                    currency = currency,
                    isToday = isToday,
                    isSelected = isSelected,
                    hasSelection = chartState.selectedDate != null,
                    showAmountLabel = !dropAmountLabels && !isZero,
                    showWeekday = true,
                    onSelectDate = onSelectDate,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MonthBarChart(
    chartState: SpendingChartState,
    niceMax: Long,
    currency: CurrencyInfo,
    today: LocalDate,
    dropAmountLabels: Boolean,
    onSelectDate: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val bars = chartState.bars

    LaunchedEffect(bars) {
        if (bars.isNotEmpty()) {
            val todayIndex = bars.indexOfFirst { it.date == today }
            val targetIndex = if (todayIndex >= 0) todayIndex else bars.lastIndex
            val approxPxPerCol = 120
            scrollState.scrollTo((targetIndex * approxPxPerCol).coerceAtMost(scrollState.maxValue))
        }
    }

    Box(modifier = modifier) {
        Gridlines(modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 36.dp, top = 20.dp))

        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
        ) {
            bars.forEach { bar ->
                val isSelected = chartState.selectedDate == bar.date
                val isToday = bar.date == today
                val isMonday = bar.date.dayOfWeek.value == 1

                BarColumn(
                    bar = bar,
                    niceMax = niceMax,
                    currency = currency,
                    isToday = isToday,
                    isSelected = isSelected,
                    hasSelection = chartState.selectedDate != null,
                    showAmountLabel = isSelected && !isZero(bar),
                    showWeekday = isMonday,
                    onSelectDate = onSelectDate,
                    modifier = Modifier.width(48.dp)
                )
            }
        }
    }
}

private fun isZero(bar: DailyBar) = bar.amountMinor == 0L

@Composable
private fun BarColumn(
    bar: DailyBar,
    niceMax: Long,
    currency: CurrencyInfo,
    isToday: Boolean,
    isSelected: Boolean,
    hasSelection: Boolean,
    showAmountLabel: Boolean,
    showWeekday: Boolean,
    onSelectDate: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    val emberColor = KabanTheme.colors.ember

    val alpha = if (hasSelection && !isSelected) 0.55f else 1.0f
    val isZero = bar.amountMinor == 0L

    val fullDateStr = bar.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH))
    val amountStr = MoneyFormatter.format(bar.amountMinor, currency)
    val accessibilityDesc = "$fullDateStr, $amountStr${if (isSelected) ", selected" else ""}"

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onSelectDate(if (isSelected) null else bar.date) }
            .clearAndSetSemantics {
                contentDescription = accessibilityDesc
                onClick {
                    onSelectDate(if (isSelected) null else bar.date)
                    true
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(20.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (showAmountLabel) {
                Text(
                    text = MoneyFormatter.formatCompact(bar.amountMinor, currency),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val barWidth = width * 0.65f
                val x = (width - barWidth) / 2f

                if (isZero) {
                    val stubHeight = 2.dp.toPx()
                    drawRect(
                        color = outlineColor.copy(alpha = alpha),
                        topLeft = Offset(x, height - stubHeight),
                        size = Size(barWidth, stubHeight)
                    )
                } else {
                    val barHeight = (height * (bar.amountMinor.toFloat() / niceMax)).coerceIn(4.dp.toPx(), height)
                    val y = height - barHeight

                    drawRoundRect(
                        color = primaryColor.copy(alpha = alpha),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    if (isToday) {
                        drawRoundRect(
                            color = emberColor.copy(alpha = alpha),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .height(32.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (showWeekday) {
                Text(
                    text = DateFormatter.formatWeekdayShort(bar.date),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                    maxLines = 1
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = bar.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha),
                    maxLines = 1
                )
                if (isToday) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(4.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(emberColor.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun Gridlines(modifier: Modifier = Modifier) {
    val outlineColor = MaterialTheme.colorScheme.outline
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val gridSteps = 2
        for (i in 0..gridSteps) {
            val y = height * i / gridSteps
            drawLine(
                color = outlineColor.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}
