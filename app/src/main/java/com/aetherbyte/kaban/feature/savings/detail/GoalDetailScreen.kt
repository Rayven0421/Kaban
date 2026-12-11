package com.aetherbyte.kaban.feature.savings.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.BudgetMeter
import com.aetherbyte.kaban.core.designsystem.components.CategoryIcon
import com.aetherbyte.kaban.core.designsystem.components.ConfirmDialog
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.MeterState
import com.aetherbyte.kaban.core.designsystem.components.SectionHeader
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.components.TransactionRow
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.navigation.ContentContainer
import kotlin.math.roundToInt

@Composable
fun GoalDetailScreen(
    onBack: () -> Unit,
    onEditGoal: (goalId: String) -> Unit,
    onDeposit: (goalId: String) -> Unit,
    onWithdraw: (goalId: String) -> Unit,
    onTransactionClick: (transactionId: String) -> Unit,
    viewModel: GoalDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                GoalDetailEvent.Close -> onBack()
            }
        }
    }

    if (showDeleteConfirmDialog && uiState.goalProgress != null) {
        val savedText = MoneyFormatter.format(uiState.goalProgress!!.savedMinor, uiState.currency)
        val message = stringResource(
            R.string.goal_delete_message,
            uiState.transactions.size,
            savedText
        )
        ConfirmDialog(
            title = stringResource(R.string.goal_delete_confirm_title),
            message = message,
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                showDeleteConfirmDialog = false
                viewModel.onDelete()
            },
            onDismiss = { showDeleteConfirmDialog = false }
        )
    }

    GoalDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEditGoal = { onEditGoal(viewModel.goalId) },
        onToggleArchive = viewModel::onToggleArchive,
        onRequestDelete = { showDeleteConfirmDialog = true },
        onDeposit = { onDeposit(viewModel.goalId) },
        onWithdraw = { onWithdraw(viewModel.goalId) },
        onTransactionClick = onTransactionClick,
        onRetry = viewModel::retry
    )
}

@Composable
fun GoalDetailContent(
    uiState: GoalDetailUiState,
    onBack: () -> Unit,
    onEditGoal: () -> Unit,
    onToggleArchive: () -> Unit,
    onRequestDelete: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onTransactionClick: (transactionId: String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val goal = uiState.goalProgress?.goal

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = goal?.name ?: stringResource(R.string.nav_savings),
            onBack = onBack,
            actions = {
                if (goal != null) {
                    IconButton(onClick = onEditGoal) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                    }
                    IconButton(onClick = onToggleArchive) {
                        Icon(
                            imageVector = if (goal.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                            contentDescription = stringResource(R.string.savings_show_archived)
                        )
                    }
                    IconButton(onClick = onRequestDelete) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.action_delete)
                        )
                    }
                }
            }
        )

        ContentContainer(layout = layout) {
            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(KabanTheme.spacing.l)
                    ) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                        Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                    }
                }
                uiState.notFound || uiState.goalProgress == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(KabanTheme.spacing.l),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorState(
                            message = uiState.generalError?.asString() ?: stringResource(R.string.error_not_found),
                            onRetry = onRetry
                        )
                    }
                }
                else -> {
                    val progress = uiState.goalProgress
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(KabanTheme.spacing.l),
                        verticalArrangement = Arrangement.spacedBy(KabanTheme.spacing.l)
                    ) {
                        // Main progress card
                        GoalHeaderCard(progress = progress, currency = uiState.currency)

                        // Stats grid
                        GoalStatsCard(progress = progress, currency = uiState.currency)

                        // Action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(KabanTheme.spacing.m)
                        ) {
                            KabanPrimaryButton(
                                text = stringResource(R.string.editor_savings_deposit),
                                onClick = onDeposit,
                                modifier = Modifier.weight(1f)
                            )
                            KabanSecondaryButton(
                                text = stringResource(R.string.editor_savings_withdrawal),
                                onClick = onWithdraw,
                                enabled = progress.savedMinor > 0L,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Contributions section
                        SectionHeader(title = stringResource(R.string.goal_detail_contributions))

                        if (uiState.transactions.isEmpty()) {
                            Text(
                                text = stringResource(R.string.goal_detail_no_contributions),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = KabanTheme.spacing.m)
                            )
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(KabanTheme.spacing.s)
                            ) {
                                uiState.transactions.forEach { item ->
                                    TransactionRow(
                                        item = item,
                                        currency = uiState.currency,
                                        onClick = { onTransactionClick(item.transaction.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalHeaderCard(
    progress: GoalProgress,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier
) {
    val percent = (progress.fraction * 100).roundToInt()
    val savedText = MoneyFormatter.format(progress.savedMinor, currency)
    val targetText = MoneyFormatter.format(progress.goal.targetAmountMinor, currency)

    KabanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryIcon(
                    iconKey = progress.goal.iconKey,
                    colorArgb = progress.goal.colorArgb,
                    iconColorArgb = progress.goal.iconColorArgb,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.m))
                Column {
                    Text(
                        text = progress.goal.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val desc = progress.goal.description
                    if (!desc.isNullOrBlank()) {
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

            BudgetMeter(
                fractionUsed = progress.fraction,
                elapsedFraction = null,
                state = if (progress.isComplete) MeterState.COMPLETE else MeterState.SAVINGS,
                description = "${progress.goal.name}, $percent% saved"
            )

            Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

            Text(
                text = stringResource(R.string.goal_saved_of, savedText, targetText, percent),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun GoalStatsCard(
    progress: GoalProgress,
    currency: CurrencyInfo,
    modifier: Modifier = Modifier
) {
    KabanCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(KabanTheme.spacing.m)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    label = stringResource(R.string.goal_detail_saved),
                    value = MoneyFormatter.format(progress.savedMinor, currency),
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    label = stringResource(R.string.goal_detail_remaining),
                    value = MoneyFormatter.format(progress.remainingMinor, currency),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    label = stringResource(R.string.goal_detail_target_date),
                    value = progress.goal.targetDate?.let { DateFormatter.formatFull(it) } ?: "-",
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    label = stringResource(R.string.goal_detail_suggested_monthly),
                    value = progress.suggestedMonthlyMinor?.let { MoneyFormatter.format(it, currency) } ?: "-",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
