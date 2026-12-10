package com.aetherbyte.kaban.feature.budgets.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.BudgetMeter
import com.aetherbyte.kaban.core.designsystem.components.CategoryIcon
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.meterStateFor
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.PaceState
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter

@Composable
fun BudgetCard(
    progress: BudgetProgress,
    currency: CurrencyInfo,
    onClick: () -> Unit,
    onSpentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOverall = progress.budget.categoryId == null
    val title = if (isOverall) {
        stringResource(R.string.budget_overall)
    } else {
        progress.categoryName ?: ""
    }

    val iconKey = if (isOverall) "account_balance_wallet" else (progress.categoryIconKey ?: "category")
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val colorArgb = if (isOverall) {
        primaryArgb
    } else {
        progress.categoryColorArgb ?: primaryArgb
    }

    val fractionUsed = progress.fractionUsed
    val meterState = meterStateFor(fractionUsed)
    val remainingFormatted = MoneyFormatter.format(progress.remainingMinor, currency)

    val (statusText, statusColor, statusIcon) = when {
        fractionUsed > 1.0 -> {
            val overAmount = progress.spentMinor - progress.budget.amountMinor
            Triple(
                stringResource(R.string.budget_status_over_budget, MoneyFormatter.format(overAmount, currency)),
                MaterialTheme.colorScheme.error,
                Icons.Outlined.Error
            )
        }
        fractionUsed >= 0.8 -> {
            Triple(
                stringResource(R.string.budget_status_near_limit),
                KabanTheme.colors.warning,
                Icons.Outlined.WarningAmber
            )
        }
        else -> when (progress.paceState) {
            PaceState.UNDER_PACE -> Triple(
                stringResource(R.string.budget_status_under_pace),
                MaterialTheme.colorScheme.onSurfaceVariant,
                Icons.Outlined.CheckCircle
            )
            PaceState.ON_PACE -> Triple(
                stringResource(R.string.budget_status_on_pace),
                MaterialTheme.colorScheme.onSurfaceVariant,
                Icons.Outlined.CheckCircle
            )
            PaceState.OVER_PACE -> Triple(
                stringResource(R.string.budget_status_over_pace),
                KabanTheme.colors.warning,
                Icons.AutoMirrored.Outlined.TrendingUp
            )
            PaceState.OVER_BUDGET -> Triple(
                stringResource(R.string.budget_status_over_budget, MoneyFormatter.format(progress.spentMinor - progress.budget.amountMinor, currency)),
                MaterialTheme.colorScheme.error,
                Icons.Outlined.Error
            )
        }
    }

    val percentInt = (fractionUsed * 100).toInt()
    val fullContentDesc = "$title budget, $percentInt percent used, $remainingFormatted remaining, $statusText"

    val spentText = stringResource(
        R.string.budget_spent_of,
        MoneyFormatter.format(progress.spentMinor, currency),
        MoneyFormatter.format(progress.budget.amountMinor, currency)
    )

    val leftText = stringResource(R.string.budget_left, remainingFormatted)

    KabanCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = fullContentDesc
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryIcon(
                    iconKey = iconKey,
                    colorArgb = colorArgb,
                    iconColorArgb = progress.categoryIconColorArgb
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.m))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

            BudgetMeter(
                fractionUsed = fractionUsed,
                elapsedFraction = progress.elapsedFraction,
                state = meterState,
                description = spentText
            )

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spentText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable(onClick = onSpentClick),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.s))
                Text(
                    text = leftText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.xs))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
        }
    }
}
