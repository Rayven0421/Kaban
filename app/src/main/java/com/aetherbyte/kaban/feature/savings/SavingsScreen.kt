package com.aetherbyte.kaban.feature.savings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.EmptyState
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.feature.savings.components.GoalCard
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun SavingsScreen(
    onAddGoal: () -> Unit,
    onGoalClick: (goalId: String) -> Unit,
    viewModel: SavingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SavingsScreenContent(
        uiState = uiState,
        onToggleArchived = viewModel::onToggleArchived,
        onRetry = viewModel::retry,
        onAddGoal = onAddGoal,
        onGoalClick = onGoalClick
    )
}

@Composable
fun SavingsScreenContent(
    uiState: SavingsUiState,
    onToggleArchived: () -> Unit,
    onRetry: () -> Unit,
    onAddGoal: () -> Unit,
    onGoalClick: (goalId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.nav_savings),
            actions = {
                IconButton(onClick = onAddGoal) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.savings_add)
                    )
                }
            }
        )

        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.showArchived,
                        onClick = onToggleArchived,
                        label = { Text(stringResource(R.string.savings_show_archived)) }
                    )
                }

                when (val goalsState = uiState.goals) {
                    is UiState.Loading -> {
                        SavingsSkeleton()
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = KabanTheme.spacing.xxxl),
                            contentAlignment = Alignment.Center
                        ) {
                            ErrorState(
                                message = goalsState.message.asString(),
                                onRetry = onRetry
                            )
                        }
                    }
                    is UiState.Empty, is UiState.Content -> {
                        val goals = (goalsState as? UiState.Content)?.data ?: emptyList()
                        if (goalsState is UiState.Empty || goals.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = KabanTheme.spacing.xxxl),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyState(
                                    icon = Icons.Outlined.Savings,
                                    title = stringResource(R.string.savings_empty_title),
                                    message = stringResource(R.string.savings_empty_message),
                                    actionLabel = stringResource(R.string.savings_add),
                                    onAction = onAddGoal
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(layout.cardGridColumns),
                                contentPadding = PaddingValues(bottom = bottomPadding),
                                horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
                                verticalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(
                                    items = goals,
                                    key = { it.goal.id }
                                ) { progress ->
                                    GoalCard(
                                        progress = progress,
                                        currency = uiState.currency,
                                        onClick = { onGoalClick(progress.goal.id) }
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
private fun SavingsSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
        Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
    }
}
