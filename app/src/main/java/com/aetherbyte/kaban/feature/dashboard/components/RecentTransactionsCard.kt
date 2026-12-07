package com.aetherbyte.kaban.feature.dashboard.components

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
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.TransactionRow
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.money.CurrencyInfo

@Composable
fun RecentTransactionsCard(
    recent: List<TransactionItem>,
    currency: CurrencyInfo,
    onTransactionClick: (String) -> Unit,
    onViewAllTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = stringResource(R.string.dashboard_recent_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                KabanTextButton(
                    text = stringResource(R.string.dashboard_view_all),
                    onClick = onViewAllTransactions
                )
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            if (recent.isEmpty()) {
                Text(
                    text = stringResource(R.string.dashboard_recent_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                recent.take(5).forEach { item ->
                    TransactionRow(
                        item = item,
                        currency = currency,
                        onClick = { onTransactionClick(item.transaction.id) }
                    )
                }
            }
        }
    }
}
