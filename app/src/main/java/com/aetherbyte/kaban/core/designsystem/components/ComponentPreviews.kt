package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies

@Preview(name = "Buttons Dark", showBackground = true)
@Composable
fun ButtonsPreviewDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Column(modifier = Modifier.padding(16.dp)) {
            KabanPrimaryButton(text = "Save", onClick = {})
            Spacer(modifier = Modifier.height(8.dp))
            KabanSecondaryButton(text = "Cancel", onClick = {})
            Spacer(modifier = Modifier.height(8.dp))
            KabanDestructiveButton(text = "Delete", onClick = {})
        }
    }
}

@Preview(name = "Cards & Amounts Light", showBackground = true)
@Composable
fun CardsPreviewLight() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        Column(modifier = Modifier.padding(16.dp)) {
            SummaryCard(
                label = "Available Balance",
                amountText = "₱24,500.00",
                icon = Icons.Outlined.AccountBalanceWallet,
                accent = KabanTheme.colors.income
            )
            Spacer(modifier = Modifier.height(8.dp))
            AmountText(
                amountMinor = 150050L,
                type = TransactionType.INCOME,
                currency = SupportedCurrencies.PHP
            )
            Spacer(modifier = Modifier.height(8.dp))
            AmountText(
                amountMinor = 25050L,
                type = TransactionType.EXPENSE,
                currency = SupportedCurrencies.PHP
            )
        }
    }
}
