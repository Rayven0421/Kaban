package com.aetherbyte.kaban.core.designsystem.charts

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate
import java.time.YearMonth

@Preview(name = "BarChart - Fixture Month (Nov 2026)", widthDp = 360, heightDp = 200)
@Composable
private fun BarChartFixturePreview() {
    val month = YearMonth.of(2026, 11)
    val daily = listOf(
        DailyTotal(LocalDate.of(2026, 11, 5), 50000L),
        DailyTotal(LocalDate.of(2026, 11, 10), 120000L),
        DailyTotal(LocalDate.of(2026, 11, 15), 66050L)
    )
    KabanTheme {
        Surface {
            BarChart(
                daily = daily,
                month = month,
                currency = SupportedCurrencies.default,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "BarChart - Empty Month", widthDp = 360, heightDp = 200)
@Composable
private fun BarChartEmptyPreview() {
    val month = YearMonth.of(2026, 11)
    KabanTheme {
        Surface {
            BarChart(
                daily = emptyList(),
                month = month,
                currency = SupportedCurrencies.default,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "BarChart - 28 Day Month (Feb 2027)", widthDp = 360, heightDp = 200)
@Composable
private fun BarChart28DaysPreview() {
    val month = YearMonth.of(2027, 2)
    KabanTheme {
        Surface {
            BarChart(
                daily = emptyList(),
                month = month,
                currency = SupportedCurrencies.default,
                showEveryDayLabel = true,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
