package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import java.time.LocalDate

@Composable
fun DayHeader(
    date: LocalDate,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() },
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = DateFormatter.formatDay(date),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun AmountText(
    amountMinor: Long,
    type: TransactionType,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium
) {
    val textStyle = style.copy(fontFeatureSettings = "tnum")
    val color = when (type) {
        TransactionType.INCOME -> KabanTheme.colors.income
        TransactionType.SAVINGS_DEPOSIT,
        TransactionType.SAVINGS_WITHDRAWAL -> KabanTheme.colors.savings
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.onSurface
    }

    val text = MoneyFormatter.formatSigned(amountMinor, type, currency)

    Text(
        text = text,
        style = textStyle,
        color = color,
        modifier = modifier
    )
}

@Composable
fun TransactionRow(
    item: TransactionItem,
    currency: CurrencyInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    tableLayout: Boolean = false
) {
    val tx = item.transaction
    val categoryName = item.categoryName ?: ""
    val categoryColor = item.categoryColorArgb ?: ColorPalette.colors[7]
    val categoryIcon = item.categoryIconKey ?: "category"

    val title = when (tx.type) {
        TransactionType.SAVINGS_DEPOSIT -> stringResource(R.string.transaction_fallback_deposit)
        TransactionType.SAVINGS_WITHDRAWAL -> stringResource(R.string.transaction_fallback_withdrawal)
        else -> tx.description.ifBlank { categoryName }
    }

    val subtitle = when (tx.type) {
        TransactionType.SAVINGS_DEPOSIT -> "${stringResource(R.string.type_savings_deposit)} · ${item.goalName ?: ""}"
        TransactionType.SAVINGS_WITHDRAWAL -> "${stringResource(R.string.type_savings_withdrawal)} · ${item.goalName ?: ""}"
        else -> "$categoryName · ${DateFormatter.formatFull(tx.occurredOn)}"
    }

    val typeLabel = when (tx.type) {
        TransactionType.INCOME -> stringResource(R.string.type_income)
        TransactionType.EXPENSE -> stringResource(R.string.type_expense)
        TransactionType.SAVINGS_DEPOSIT -> stringResource(R.string.type_savings_deposit)
        TransactionType.SAVINGS_WITHDRAWAL -> stringResource(R.string.type_savings_withdrawal)
    }

    val formattedAmount = MoneyFormatter.formatSigned(tx.amountMinor, tx.type, currency)
    val categoryOrGoal = when (tx.type) {
        TransactionType.SAVINGS_DEPOSIT,
        TransactionType.SAVINGS_WITHDRAWAL -> item.goalName ?: ""
        else -> categoryName
    }
    val descPart = if (tx.description.isNotBlank()) ", ${tx.description}" else ""
    val contentDesc = "$typeLabel, $formattedAmount, $categoryOrGoal, ${DateFormatter.formatFull(tx.occurredOn)}$descPart"

    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (tableLayout) 56.dp else 64.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = contentDesc
            },
        color = backgroundColor
    ) {
        if (tableLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = DateFormatter.formatFull(tx.occurredOn),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.2f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(2f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.5f)
                ) {
                    CategoryIcon(
                        iconKey = categoryIcon,
                        colorArgb = categoryColor,
                        iconColorArgb = item.categoryIconColorArgb,
                        size = 24.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = categoryOrGoal,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AmountText(
                    amountMinor = tx.amountMinor,
                    type = tx.type,
                    currency = currency,
                    modifier = Modifier.weight(1.2f)
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    CategoryIcon(
                        iconKey = categoryIcon,
                        colorArgb = categoryColor,
                        iconColorArgb = item.categoryIconColorArgb,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                AmountText(
                    amountMinor = tx.amountMinor,
                    type = tx.type,
                    currency = currency
                )
            }
        }
    }
}
