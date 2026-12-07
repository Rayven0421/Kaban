package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.charts.BarChart
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import java.time.YearMonth

@Composable
fun SpendingBarChartCard(
    daily: List<DailyTotal>,
    month: YearMonth,
    currency: CurrencyInfo,
    showEveryDayLabel: Boolean = false,
    modifier: Modifier = Modifier
) {
    KabanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Text(
                text = stringResource(R.string.dashboard_chart_spending),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
            BarChart(
                daily = daily,
                month = month,
                currency = currency,
                showEveryDayLabel = showEveryDayLabel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (showEveryDayLabel) 200.dp else 160.dp)
            )
        }
    }
}
