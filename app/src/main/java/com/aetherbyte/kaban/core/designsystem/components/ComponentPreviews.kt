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
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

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

@Preview(name = "Inputs Preview", showBackground = true)
@Composable
fun InputsPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Column(modifier = Modifier.padding(16.dp)) {
            MoneyField(
                value = "150.50",
                onValueChange = {},
                currency = SupportedCurrencies.PHP,
                error = UiText.Plain("Enter a valid amount.")
            )
            Spacer(modifier = Modifier.height(8.dp))
            KabanTextField(
                value = "Groceries",
                onValueChange = {},
                label = "Description",
                maxLength = 200
            )
            Spacer(modifier = Modifier.height(8.dp))
            SegmentedTypeSelector(
                options = listOf(
                    SegmentOption("Expense", "Expense"),
                    SegmentOption("Income", "Income"),
                    SegmentOption("Savings", "Savings")
                ),
                selected = "Expense",
                onSelect = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            MonthStepper(
                label = "November 2026",
                onPrevious = {},
                onNext = {},
                canGoNext = false
            )
        }
    }
}

@Preview(name = "Categories & Transactions Preview", showBackground = true)
@Composable
fun CategoriesTransactionsPreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Column(modifier = Modifier.padding(16.dp)) {
            CategoryChip(
                label = "Food & Dining",
                iconKey = "restaurant",
                colorArgb = ColorPalette.colors[0],
                selected = true,
                onClick = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            DayHeader(date = LocalDate.of(2026, 11, 5))
            TransactionRow(
                item = TransactionItem(
                    transaction = Transaction(
                        id = "1",
                        type = TransactionType.EXPENSE,
                        amountMinor = 25050L,
                        occurredOn = LocalDate.of(2026, 11, 5),
                        categoryId = "c1",
                        description = "Lunch",
                        createdAt = 0L,
                        updatedAt = 0L
                    ),
                    categoryName = "Food & Dining",
                    categoryColorArgb = ColorPalette.colors[0],
                    categoryIconKey = "restaurant"
                ),
                currency = SupportedCurrencies.PHP,
                onClick = {}
            )
        }
    }
}

@Preview(name = "Auth Components Dark", showBackground = true)
@Composable
fun AuthComponentsPreviewDark() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        Column(modifier = Modifier.padding(16.dp)) {
            SocialSignInButton(
                provider = SocialProvider.GOOGLE,
                onClick = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            SocialSignInButton(
                provider = SocialProvider.FACEBOOK,
                onClick = {}
            )
            Spacer(modifier = Modifier.height(8.dp))
            PasswordField(
                value = "secret123",
                onValueChange = {},
                label = "Password"
            )
            Spacer(modifier = Modifier.height(8.dp))
            AvatarInitial(name = "Alex")
        }
    }
}
