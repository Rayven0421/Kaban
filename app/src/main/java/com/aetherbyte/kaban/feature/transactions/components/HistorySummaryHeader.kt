package com.aetherbyte.kaban.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun HistorySummaryHeader(
    summaryState: UiState<HistorySummary>,
    currency: CurrencyInfo,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (summaryState) {
        is UiState.Content -> {
            val summary = summaryState.data
            val incomeStr = MoneyFormatter.format(summary.incomeMinor, currency)
            val expenseStr = MoneyFormatter.format(summary.expenseMinor, currency)
            val text = pluralStringResource(
                R.plurals.history_summary,
                summary.count,
                summary.count,
                incomeStr,
                expenseStr
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier
            )
        }
        is UiState.Loading -> {
            ShimmerBox(
                modifier = modifier
                    .fillMaxWidth()
                    .height(20.dp)
            )
        }
        is UiState.Error -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.error_unknown),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                KabanTextButton(
                    text = stringResource(R.string.history_retry),
                    onClick = onRetry
                )
            }
        }
        is UiState.Empty -> {
            // Nothing to show
        }
    }
}
