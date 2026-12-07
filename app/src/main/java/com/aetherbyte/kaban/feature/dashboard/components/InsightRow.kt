package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightRow(
    currentMonthExpenseMinor: Long,
    previousMonthExpenseMinor: Long,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier
) {
    val showComparison = previousMonthExpenseMinor > 0L
    val diff = currentMonthExpenseMinor - previousMonthExpenseMinor

    if (!showComparison || diff == 0L) return

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KabanTheme.spacing.s),
        verticalArrangement = Arrangement.spacedBy(KabanTheme.spacing.s)
    ) {
        val text = if (diff > 0) {
            stringResource(R.string.dashboard_insight_more, MoneyFormatter.format(diff, currency))
        } else {
            stringResource(R.string.dashboard_insight_less, MoneyFormatter.format(abs(diff), currency))
        }
        AssistChip(
            onClick = {},
            label = { Text(text = text, style = MaterialTheme.typography.bodySmall) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
