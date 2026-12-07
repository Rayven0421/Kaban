package com.aetherbyte.kaban.core.designsystem.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun BarChart(
    daily: List<DailyTotal>,
    month: YearMonth,
    currency: CurrencyInfo,
    showEveryDayLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    val daysInMonth = month.lengthOfMonth()
    val dailyMap = daily.associateBy { it.date.dayOfMonth }
    val allDays = (1..daysInMonth).map { day ->
        dailyMap[day]?.amountMinor ?: 0L
    }

    val totalSpending = allDays.sum()
    val maxDaily = allDays.maxOrNull() ?: 0L
    val niceMaxVal = ChartMath.niceMax(maxDaily)

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline
    val emberColor = KabanTheme.colors.ember

    val highestDayIndex = allDays.indices.maxByOrNull { allDays[it] }
    val highestDate = highestDayIndex?.let { month.atDay(it + 1) }
    val highestAmount = highestDayIndex?.let { allDays[it] } ?: 0L

    val contentDesc = if (totalSpending == 0L) {
        stringResource(R.string.chart_bar_empty)
    } else {
        stringResource(
            R.string.chart_bar_description,
            MoneyFormatter.format(totalSpending, currency),
            highestDate?.let { DateFormatter.formatFull(it) } ?: "",
            MoneyFormatter.format(highestAmount, currency)
        )
    }

    val labelStep = if (showEveryDayLabel) 1 else 5

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .semantics { contentDescription = contentDesc },
        color = Color.Transparent
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                val width = size.width
                val height = size.height - 24.dp.toPx()

                // 3 horizontal gridlines
                val gridSteps = 3
                for (i in 0..gridSteps) {
                    val y = height * i / gridSteps
                    drawLine(
                        color = outlineColor.copy(alpha = 0.3f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (allDays.isNotEmpty()) {
                    val barWidth = (width / allDays.size).coerceAtLeast(6.dp.toPx())
                    val spacing = (width - (barWidth * allDays.size)) / (allDays.size.coerceAtLeast(1))

                    allDays.forEachIndexed { index, amount ->
                        val barHeight = if (niceMaxVal > 0) (height * (amount.toFloat() / niceMaxVal)).coerceAtMost(height) else 0f
                        val x = index * (barWidth + spacing) + spacing / 2
                        val y = height - barHeight

                        val isToday = month.atDay(index + 1) == LocalDate.now()
                        val barColor = primaryColor

                        if ((index + 1) % labelStep == 0) {
                            // Day label position marker or reference
                        }

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight.coerceAtLeast(2.dp.toPx())),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )

                        if (isToday) {
                            drawRoundRect(
                                color = emberColor,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight.coerceAtLeast(2.dp.toPx())),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}
