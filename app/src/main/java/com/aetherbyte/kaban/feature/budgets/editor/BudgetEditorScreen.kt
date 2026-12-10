package com.aetherbyte.kaban.feature.budgets.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.CategoryPicker
import com.aetherbyte.kaban.core.designsystem.components.ConfirmDialog
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.core.designsystem.components.KabanDestructiveButton
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.MonthStepper
import com.aetherbyte.kaban.core.designsystem.components.MoneyField
import com.aetherbyte.kaban.core.designsystem.components.SegmentOption
import com.aetherbyte.kaban.core.designsystem.components.SegmentedTypeSelector
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.format.DateFormatter

@Composable
fun BudgetEditorScreen(
    onClose: () -> Unit,
    viewModel: BudgetEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.dismissed) {
        if (uiState.dismissed) {
            onClose()
        }
    }

    if (uiState.showDeleteConfirmDialog) {
        ConfirmDialog(
            title = stringResource(R.string.budget_delete_confirm_title),
            message = stringResource(R.string.budget_delete_confirm_message),
            confirmLabel = stringResource(R.string.action_delete),
            destructive = true,
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDeleteConfirm
        )
    }

    BudgetEditorContent(
        uiState = uiState,
        onClose = onClose,
        onScopeChange = viewModel::onScopeChange,
        onCategoryChange = viewModel::onCategoryChange,
        onAmountChange = viewModel::onAmountChange,
        onPreviousApplyFromMonth = viewModel::onPreviousApplyFromMonth,
        onNextApplyFromMonth = viewModel::onNextApplyFromMonth,
        onSave = viewModel::onSave,
        onEndBudget = { viewModel.onEndBudget(uiState.applyFromMonth) },
        onDeleteClick = viewModel::onDeleteClick
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetEditorContent(
    uiState: BudgetEditorUiState,
    onClose: () -> Unit,
    onScopeChange: (Boolean) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPreviousApplyFromMonth: () -> Unit,
    onNextApplyFromMonth: () -> Unit,
    onSave: () -> Unit,
    onEndBudget: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (uiState.isEditMode) {
        stringResource(R.string.budget_editor_title_edit)
    } else {
        stringResource(R.string.budget_editor_title_add)
    }

    EditorContainer(
        title = title,
        onClose = onClose,
        footer = {
            KabanPrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = onSave,
                loading = uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_save")
            )
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KabanTheme.spacing.l)
        ) {
            if (uiState.showOverlapBanner) {
                Text(
                    text = stringResource(R.string.error_budget_overlap),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = KabanTheme.spacing.m)
                )
            }

            uiState.generalError?.let { err ->
                Text(
                    text = err.asString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = KabanTheme.spacing.m)
                )
            }

            if (!uiState.isEditMode) {
                Text(
                    text = stringResource(R.string.budget_editor_scope),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = KabanTheme.spacing.s)
                )
                SegmentedTypeSelector(
                    options = listOf(
                        SegmentOption(true, stringResource(R.string.budget_editor_scope_overall)),
                        SegmentOption(false, stringResource(R.string.budget_editor_scope_category))
                    ),
                    selected = uiState.isOverall,
                    onSelect = onScopeChange,
                    modifier = Modifier.padding(bottom = KabanTheme.spacing.l)
                )

                if (!uiState.isOverall) {
                    Text(
                        text = stringResource(R.string.editor_amount),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = KabanTheme.spacing.s)
                    )
                    CategoryPicker(
                        items = uiState.categories,
                        selectedId = uiState.selectedCategoryId,
                        onSelect = onCategoryChange,
                        labelProvider = { it.name },
                        iconKeyProvider = { it.iconKey },
                        colorArgbProvider = { it.colorArgb },
                        idProvider = { it.id },
                        iconColorArgbProvider = { it.iconColorArgb },
                        modifier = Modifier.padding(bottom = KabanTheme.spacing.l)
                    )
                }
            }

            Text(
                text = stringResource(R.string.editor_amount),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = KabanTheme.spacing.s)
            )
            MoneyField(
                value = uiState.amountText,
                onValueChange = onAmountChange,
                currency = uiState.currency,
                error = uiState.amountIssue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_amount")
            )
            Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

            if (uiState.isEditMode) {
                Text(
                    text = stringResource(R.string.budget_editor_apply_from),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = KabanTheme.spacing.s)
                )
                MonthStepper(
                    label = DateFormatter.formatMonth(uiState.applyFromMonth),
                    onPrevious = onPreviousApplyFromMonth,
                    onNext = onNextApplyFromMonth,
                    canGoNext = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = KabanTheme.spacing.l)
                )

                Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                KabanTextButton(
                    text = stringResource(R.string.budget_editor_end, DateFormatter.formatMonth(uiState.applyFromMonth)),
                    onClick = onEndBudget,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

                KabanDestructiveButton(
                    text = stringResource(R.string.budget_editor_delete),
                    onClick = onDeleteClick,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = stringResource(R.string.budget_editor_applies, DateFormatter.formatMonth(uiState.applyFromMonth)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
