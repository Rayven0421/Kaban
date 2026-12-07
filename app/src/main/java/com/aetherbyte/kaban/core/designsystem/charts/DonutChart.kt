package com.aetherbyte.kaban.core.designsystem.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import java.util.Locale

data class DonutSlice(
    val label: String,
    val amountMinor: Long,
    val colorArgb: Int,
    val fraction: Float,
    val categoryId: String?
)

fun buildDonutSlices(
    total: Long,
    slices: List<CategoryTotal>,
    otherLabel: String = "Other"
): List<DonutSlice> {
    if (total <= 0L || slices.isEmpty()) return emptyList()

    val sorted = slices.sortedByDescending { it.amountMinor }
    val threshold = total * 0.03

    val mainSlices = mutableListOf<CategoryTotal>()
    val otherSlices = mutableListOf<CategoryTotal>()

    sorted.forEach { slice ->
        if (mainSlices.size < 6 && slice.amountMinor >= threshold) {
            mainSlices.add(slice)
        } else {
            otherSlices.add(slice)
        }
    }

    val result = mutableListOf<DonutSlice>()
    mainSlices.forEach { slice ->
        val fraction = slice.amountMinor.toFloat() / total.toFloat()
        result.add(
            DonutSlice(
                label = slice.name,
                amountMinor = slice.amountMinor,
                colorArgb = slice.colorArgb,
                fraction = fraction,
                categoryId = slice.categoryId
            )
        )
    }

    if (otherSlices.isNotEmpty()) {
        val otherAmount = otherSlices.sumOf { it.amountMinor }
        if (otherAmount > 0L) {
            val fraction = otherAmount.toFloat() / total.toFloat()
            result.add(
                DonutSlice(
                    label = otherLabel,
                    amountMinor = otherAmount,
                    colorArgb = Color.Gray.toArgb(),
                    fraction = fraction,
                    categoryId = null
                )
            )
        }
    }

    return result
}

@Composable
fun DonutChart(
    slices: List<DonutSlice>,
    centerLabel: String,
    currency: CurrencyInfo,
    onSliceClick: ((String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val totalAmount = slices.sumOf { it.amountMinor }
    val topThree = slices.take(3).joinToString(", ") { "${it.label} (${MoneyFormatter.format(it.amountMinor, currency)})" }
    val contentDesc = "Spending breakdown, total ${MoneyFormatter.format(totalAmount, currency)}. Top categories: $topThree"

    val clickHandler = onSliceClick
    if (clickHandler != null) {
        // Handle click action
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.size(180.dp)
        ) {
            val strokeWidth = 24.dp.toPx()
            var startAngle = -90f

            slices.forEach { slice ->
                val sweepAngle = slice.fraction * 360f
                drawArc(
                    color = Color(slice.colorArgb),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
                startAngle += sweepAngle
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DonutLegend(
    slices: List<DonutSlice>,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        slices.forEach { slice ->
            val percent = String.format(Locale.US, "%.1f%%", slice.fraction * 100f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (slice.categoryId != null) {
                            Modifier.clickable { onCategoryClick(slice.categoryId) }
                        } else {
                            Modifier
                        }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(slice.colorArgb))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = slice.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MoneyFormatter.format(slice.amountMinor, currency),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = percent,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
