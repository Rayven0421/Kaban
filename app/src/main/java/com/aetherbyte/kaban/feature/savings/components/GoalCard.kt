package com.aetherbyte.kaban.feature.savings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.BudgetMeter
import com.aetherbyte.kaban.core.designsystem.components.CategoryIcon
import com.aetherbyte.kaban.core.designsystem.components.MeterState
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import kotlin.math.roundToInt

@Composable
fun GoalCard(
    progress: GoalProgress,
    currency: CurrencyInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val percent = (progress.fraction * 100).roundToInt()
    val savedText = MoneyFormatter.format(progress.savedMinor, currency)
    val targetText = MoneyFormatter.format(progress.goal.targetAmountMinor, currency)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    iconKey = progress.goal.iconKey,
                    colorArgb = progress.goal.colorArgb,
                    iconColorArgb = progress.goal.iconColorArgb,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.m))
                Text(
                    text = progress.goal.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

            BudgetMeter(
                fractionUsed = progress.fraction,
                elapsedFraction = null,
                state = if (progress.isComplete) MeterState.COMPLETE else MeterState.SAVINGS,
                description = "${progress.goal.name}, $percent% saved"
            )

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            Text(
                text = stringResource(R.string.goal_saved_of, savedText, targetText, percent),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (progress.goal.targetDate != null) {
                Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                Text(
                    text = stringResource(
                        R.string.goal_target_date,
                        DateFormatter.formatFull(progress.goal.targetDate)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if ((progress.suggestedMonthlyMinor != null) && !progress.isComplete) {
                Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                val suggestedText = MoneyFormatter.format(progress.suggestedMonthlyMinor, currency)
                Text(
                    text = stringResource(R.string.goal_suggested_monthly, suggestedText),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (progress.isComplete) {
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = KabanTheme.colors.savings,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = stringResource(R.string.goal_reached),
                        style = MaterialTheme.typography.labelMedium,
                        color = KabanTheme.colors.savings,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
