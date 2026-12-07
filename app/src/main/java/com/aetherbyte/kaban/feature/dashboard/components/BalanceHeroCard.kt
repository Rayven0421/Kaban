package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun BalanceHeroCard(
    availableBalanceMinor: Long,
    totalSavingsMinor: Long,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier
) {
    val totalFundsMinor = availableBalanceMinor + totalSavingsMinor
    val isNegative = availableBalanceMinor < 0

    KabanCard(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            KabanTheme.colors.heroGlow,
                            KabanTheme.colors.heroGlow.copy(alpha = 0f)
                        ),
                        radius = 400f
                    )
                )
                .padding(KabanTheme.spacing.l)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.dashboard_balance_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                Text(
                    text = MoneyFormatter.format(availableBalanceMinor, currency),
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (isNegative) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                if (isNegative) {
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                    Text(
                        text = stringResource(R.string.dashboard_balance_negative),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                Text(
                    text = stringResource(
                        R.string.dashboard_total_funds,
                        MoneyFormatter.format(totalFundsMinor, currency),
                        MoneyFormatter.format(totalSavingsMinor, currency)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
