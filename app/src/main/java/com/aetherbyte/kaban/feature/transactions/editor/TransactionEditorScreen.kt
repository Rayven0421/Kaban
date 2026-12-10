package com.aetherbyte.kaban.feature.transactions.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.CategoryPicker
import com.aetherbyte.kaban.core.designsystem.components.CategoryPickerBottomSheet
import com.aetherbyte.kaban.core.designsystem.components.CategorySelectorField
import com.aetherbyte.kaban.core.designsystem.components.ConfirmDialog
import com.aetherbyte.kaban.core.designsystem.components.DateField
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanDestructiveButton
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.components.MoneyField
import com.aetherbyte.kaban.core.designsystem.components.SegmentOption
import com.aetherbyte.kaban.core.designsystem.components.SegmentedTypeSelector
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import java.time.LocalDate

@Composable
fun TransactionEditorScreen(
    uiState: TransactionEditorUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onGoalSelect: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: (addAnother: Boolean) -> Unit,
    onDelete: () -> Unit,
    onDismissError: () -> Unit,
    onCreateGoal: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onCreateCategory: ((CategoryKind) -> Unit)? = null
) {
    var showDiscardDialog by remember { mutableStateOf(false) }

    val hasUnsavedChanges = uiState.hasUnsavedChanges

    val handleClose = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onClose()
        }
    }

    BackHandler(enabled = true) {
        handleClose()
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = stringResource(R.string.editor_discard_title),
            message = stringResource(R.string.editor_discard_message),
            confirmLabel = stringResource(R.string.action_confirm),
            destructive = true,
            onConfirm = {
                showDiscardDialog = false
                onClose()
            },
            onDismiss = {
                showDiscardDialog = false
            }
        )
    }

    TransactionEditorContent(
        uiState = uiState,
        onTypeChange = onTypeChange,
        onAmountChange = onAmountChange,
        onCategorySelect = onCategorySelect,
        onGoalSelect = onGoalSelect,
        onDateChange = onDateChange,
        onDescriptionChange = onDescriptionChange,
        onNoteChange = onNoteChange,
        onSave = onSave,
        onDelete = onDelete,
        onDismissError = onDismissError,
        onCreateGoal = onCreateGoal,
        onClose = handleClose,
        onCreateCategory = onCreateCategory,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditorContent(
    uiState: TransactionEditorUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onGoalSelect: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: (addAnother: Boolean) -> Unit,
    onDelete: () -> Unit,
    onDismissError: () -> Unit,
    onCreateGoal: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onCreateCategory: ((CategoryKind) -> Unit)? = null
) {
    val title = if (uiState.isEditMode) {
        stringResource(R.string.editor_title_edit)
    } else {
        stringResource(R.string.editor_title_new)
    }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(uiState.isEditMode) {
        if (!uiState.isEditMode) {
            focusRequester.requestFocus()
        }
    }

    var showCategoryPickerSheet by remember { mutableStateOf(false) }
    val selectedCategory = remember(uiState.categories, uiState.form.categoryId) {
        uiState.categories.firstOrNull { it.id == uiState.form.categoryId }
    }

    EditorContainer(
        title = title,
        onClose = onClose,
        modifier = modifier,
        footer = {
            if (uiState.notFound) {
                KabanSecondaryButton(
                    text = stringResource(R.string.action_close),
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.addedCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = com.aetherbyte.kaban.core.designsystem.theme.PillShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.editor_added_count, uiState.addedCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isEditMode) {
                            KabanDestructiveButton(
                                text = stringResource(R.string.action_delete),
                                onClick = onDelete,
                                loading = uiState.form.isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("editor_delete")
                            )
                            KabanPrimaryButton(
                                text = stringResource(R.string.action_save),
                                onClick = { onSave(false) },
                                loading = uiState.form.isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("editor_save")
                            )
                        } else {
                            KabanSecondaryButton(
                                text = stringResource(R.string.editor_save_another),
                                onClick = { onSave(true) },
                                enabled = !uiState.form.isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("editor_save_another")
                            )
                            KabanPrimaryButton(
                                text = stringResource(R.string.action_save),
                                onClick = { onSave(false) },
                                loading = uiState.form.isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("editor_save")
                            )
                        }
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.notFound) {
                ErrorState(
                    message = stringResource(R.string.error_not_found),
                    onRetry = onClose
                )
            } else {
                val generalError = uiState.form.generalError
                if (generalError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDismissError() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = generalError.asString(),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 1. Type selector
                val topLevelSelected = when (uiState.form.type) {
                    TransactionType.EXPENSE -> TransactionType.EXPENSE
                    TransactionType.INCOME -> TransactionType.INCOME
                    TransactionType.SAVINGS_DEPOSIT, TransactionType.SAVINGS_WITHDRAWAL -> TransactionType.SAVINGS_DEPOSIT
                }

                SegmentedTypeSelector(
                    options = listOf(
                        SegmentOption(TransactionType.EXPENSE, stringResource(R.string.editor_type_expense)),
                        SegmentOption(TransactionType.INCOME, stringResource(R.string.editor_type_income)),
                        SegmentOption(TransactionType.SAVINGS_DEPOSIT, stringResource(R.string.editor_type_savings))
                    ),
                    selected = topLevelSelected,
                    onSelect = { selectedType ->
                        if (selectedType == TransactionType.SAVINGS_DEPOSIT) {
                            if (uiState.form.type != TransactionType.SAVINGS_DEPOSIT && uiState.form.type != TransactionType.SAVINGS_WITHDRAWAL) {
                                onTypeChange(TransactionType.SAVINGS_DEPOSIT)
                            }
                        } else {
                            onTypeChange(selectedType)
                        }
                    }
                )

                if (uiState.form.type == TransactionType.SAVINGS_DEPOSIT || uiState.form.type == TransactionType.SAVINGS_WITHDRAWAL) {
                    SegmentedTypeSelector(
                        options = listOf(
                            SegmentOption(TransactionType.SAVINGS_DEPOSIT, stringResource(R.string.editor_savings_deposit)),
                            SegmentOption(TransactionType.SAVINGS_WITHDRAWAL, stringResource(R.string.editor_savings_withdrawal))
                        ),
                        selected = uiState.form.type,
                        onSelect = onTypeChange
                    )
                }

                // 2. Amount field
                val amountIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.AMOUNT }
                MoneyField(
                    value = uiState.form.amountText,
                    onValueChange = onAmountChange,
                    currency = uiState.currency,
                    error = amountIssue?.toUiText(),
                    focusRequester = focusRequester,
                    testTag = "editor_amount"
                )

                // 3. Category or Goal selection
                val isSavings = uiState.form.type == TransactionType.SAVINGS_DEPOSIT || uiState.form.type == TransactionType.SAVINGS_WITHDRAWAL
                if (isSavings) {
                    if (uiState.goals.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.editor_no_goals),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            KabanSecondaryButton(
                                text = stringResource(R.string.editor_create_goal),
                                onClick = onCreateGoal
                            )
                        }
                    } else {
                        val goalIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.GOAL }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            CategoryPicker(
                                items = uiState.goals,
                                selectedId = uiState.form.goalId,
                                onSelect = onGoalSelect,
                                labelProvider = { it.name },
                                iconKeyProvider = { it.iconKey },
                                colorArgbProvider = { it.colorArgb },
                                idProvider = { it.id }
                            )
                            if (goalIssue != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = goalIssue.toUiText().asString(),
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // 4. Helper text for Savings withdrawal
                    if (uiState.form.type == TransactionType.SAVINGS_WITHDRAWAL && uiState.form.goalId != null) {
                        Text(
                            text = stringResource(
                                R.string.editor_goal_saved_hint,
                                MoneyFormatter.format(uiState.savedInSelectedGoalMinor, uiState.currency)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val categoryIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.CATEGORY }
                    CategorySelectorField(
                        selectedCategory = selectedCategory,
                        onClick = { showCategoryPickerSheet = true },
                        error = categoryIssue?.toUiText(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (showCategoryPickerSheet) {
                        val currentKind = when (uiState.form.type) {
                            TransactionType.EXPENSE -> CategoryKind.EXPENSE
                            TransactionType.INCOME -> CategoryKind.INCOME
                            else -> CategoryKind.EXPENSE
                        }
                        CategoryPickerBottomSheet(
                            categories = uiState.categories,
                            selectedCategoryId = uiState.form.categoryId,
                            onCategorySelect = { category ->
                                onCategorySelect(category.id)
                                showCategoryPickerSheet = false
                            },
                            onDismissRequest = { showCategoryPickerSheet = false },
                            onCreateCategory = onCreateCategory?.let {
                                {
                                    showCategoryPickerSheet = false
                                    it(currentKind)
                                }
                            }
                        )
                    }
                }

                // 5. DateField
                val dateIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.DATE }
                DateField(
                    date = uiState.form.date,
                    onDateSelected = onDateChange,
                    label = stringResource(R.string.editor_date),
                    error = dateIssue?.toUiText()
                )

                // 6. Description
                val descriptionIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.DESCRIPTION }
                KabanTextField(
                    value = uiState.form.description,
                    onValueChange = onDescriptionChange,
                    label = stringResource(R.string.editor_description),
                    error = descriptionIssue?.toUiText(),
                    maxLength = 200,
                    singleLine = true
                )

                // 7. Note
                val noteIssue = uiState.form.issues.firstOrNull { it.field == ValidationField.NOTE }
                KabanTextField(
                    value = uiState.form.note ?: "",
                    onValueChange = onNoteChange,
                    label = stringResource(R.string.editor_note),
                    error = noteIssue?.toUiText(),
                    maxLength = 1000,
                    singleLine = false,
                    minLines = 3
                )
            }
        }
    }
}
