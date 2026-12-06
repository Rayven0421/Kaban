package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.designsystem.theme.withTabularFigures
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun AmountText(
    amountMinor: Long,
    type: TransactionType,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current
) {
    val signedFormatted = MoneyFormatter.formatSigned(amountMinor, type, currency)
    val color = when (type) {
        TransactionType.INCOME -> KabanTheme.colors.income
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.onSurface
        TransactionType.SAVINGS_DEPOSIT,
        TransactionType.SAVINGS_WITHDRAWAL -> KabanTheme.colors.savings
    }

    Text(
        text = signedFormatted,
        modifier = modifier,
        style = style.withTabularFigures(),
        color = color
    )
}
