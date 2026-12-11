package com.aetherbyte.kaban.feature.savings.editor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.components.AppearancePicker
import com.aetherbyte.kaban.core.designsystem.components.ConfirmDialog
import com.aetherbyte.kaban.core.designsystem.components.DateField
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.components.MoneyField
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.money.MoneyParseResult
import com.aetherbyte.kaban.domain.money.MoneyParser
import com.aetherbyte.kaban.feature.savings.components.GoalCard

@Composable
fun GoalEditorScreen(
    onDismiss: () -> Unit,
    viewModel: GoalEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                GoalEditorEvent.Close -> onDismiss()
            }
        }
    }

    val handleClose = {
        if (uiState.hasUnsavedChanges) {
            showConfirmDialog = true
        } else {
            onDismiss()
        }
    }

    if (showConfirmDialog) {
        ConfirmDialog(
            title = stringResource(R.string.editor_discard_title),
            message = stringResource(R.string.editor_discard_message),
            confirmLabel = stringResource(R.string.action_confirm),
            onConfirm = onDismiss,
            onDismiss = { showConfirmDialog = false }
        )
    }

    GoalEditorContent(
        uiState = uiState,
        onClose = handleClose,
        onNameChange = viewModel::onNameChange,
        onTargetAmountChange = viewModel::onTargetAmountChange,
        onTargetDateChange = viewModel::onTargetDateChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onColorSelect = viewModel::onColorSelect,
        onIconColorSelect = viewModel::onIconColorSelect,
        onSeparateColorsToggle = viewModel::onSeparateColorsToggle,
        onIconSelect = viewModel::onIconSelect,
        onSave = viewModel::onSave
    )
}

@Composable
fun GoalEditorContent(
    uiState: GoalEditorUiState,
    onClose: () -> Unit,
    onNameChange: (String) -> Unit,
    onTargetAmountChange: (String) -> Unit,
    onTargetDateChange: (java.time.LocalDate?) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onColorSelect: (Int) -> Unit,
    onIconColorSelect: (Int) -> Unit,
    onSeparateColorsToggle: (Boolean) -> Unit,
    onIconSelect: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (uiState.isEditMode) {
        stringResource(R.string.goal_editor_title_edit)
    } else {
        stringResource(R.string.goal_editor_title_add)
    }

    var showDescriptionInput by remember { mutableStateOf(uiState.description.isNotBlank()) }

    EditorContainer(
        title = title,
        onClose = onClose,
        modifier = modifier,
        footer = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(KabanTheme.spacing.l),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                KabanSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onClose
                )
                Spacer(modifier = Modifier.width(KabanTheme.spacing.m))
                KabanPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = onSave,
                    loading = uiState.isSaving,
                    modifier = Modifier.testTag("goal_save")
                )
            }
        }
    ) {
        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(KabanTheme.spacing.l)
                ) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    )
                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    )
                }
            }
            uiState.notFound -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(KabanTheme.spacing.l),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        message = stringResource(R.string.error_not_found),
                        onRetry = onClose
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(KabanTheme.spacing.l),
                    verticalArrangement = Arrangement.spacedBy(KabanTheme.spacing.m)
                ) {
                    val nameError = uiState.issues.firstOrNull { it.field == ValidationField.NAME }?.toUiText()
                    val targetAmountError = uiState.issues.firstOrNull { it.field == ValidationField.TARGET_AMOUNT }?.toUiText()
                    val targetDateError = uiState.issues.firstOrNull { it.field == ValidationField.TARGET_DATE }?.toUiText()
                    val descError = uiState.issues.firstOrNull { it.field == ValidationField.DESCRIPTION }?.toUiText()

                    // Live Savings Goal Preview Card
                    val parsedAmount = MoneyParser.parse(uiState.targetAmountText, uiState.currency)
                    val targetMinor = when (parsedAmount) {
                        is MoneyParseResult.Success -> parsedAmount.amountMinor
                        is MoneyParseResult.Failure -> 100000L
                    }
                    val previewGoal = SavingsGoal(
                        id = "preview",
                        name = uiState.name.ifBlank { stringResource(R.string.goal_editor_title_add) },
                        targetAmountMinor = targetMinor,
                        targetDate = uiState.targetDate,
                        description = uiState.description.ifBlank { null },
                        colorArgb = uiState.colorArgb,
                        iconColorArgb = if (uiState.isSeparateColors) uiState.iconColorArgb else null,
                        iconKey = uiState.iconKey,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    val previewProgress = GoalProgress(
                        goal = previewGoal,
                        savedMinor = 0L,
                        remainingMinor = targetMinor,
                        fraction = 0.0,
                        isComplete = false
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.editor_category_preview),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GoalCard(
                            progress = previewProgress,
                            currency = uiState.currency,
                            onClick = {}
                        )
                    }

                    KabanTextField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        label = stringResource(R.string.goal_editor_name),
                        error = nameError,
                        maxLength = 60,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_name")
                    )

                    Text(
                        text = stringResource(R.string.goal_editor_target_amount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    MoneyField(
                        value = uiState.targetAmountText,
                        onValueChange = onTargetAmountChange,
                        currency = uiState.currency,
                        error = targetAmountError,
                        modifier = Modifier.testTag("goal_target_amount")
                    )

                    if (uiState.targetDate != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DateField(
                                date = uiState.targetDate,
                                onDateSelected = { onTargetDateChange(it) },
                                label = stringResource(R.string.goal_editor_target_date),
                                maxDate = java.time.LocalDate.of(2100, 12, 31),
                                error = targetDateError,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onTargetDateChange(null) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.action_cancel)
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = stringResource(R.string.goal_editor_no_target_date),
                            onValueChange = {},
                            readOnly = true,
                            enabled = true,
                            label = { Text(stringResource(R.string.goal_editor_target_date)) },
                            trailingIcon = {
                                IconButton(onClick = { onTargetDateChange(java.time.LocalDate.now().plusMonths(6)) }) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTargetDateChange(java.time.LocalDate.now().plusMonths(6)) },
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }

                    if (!showDescriptionInput && uiState.description.isBlank()) {
                        KabanTextButton(
                            text = stringResource(R.string.goal_editor_add_description),
                            onClick = { showDescriptionInput = true }
                        )
                    } else {
                        KabanTextField(
                            value = uiState.description,
                            onValueChange = onDescriptionChange,
                            label = stringResource(R.string.goal_editor_description),
                            error = descError,
                            maxLength = 200,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    AppearancePicker(
                        selectedColorArgb = uiState.colorArgb,
                        onColorSelect = onColorSelect,
                        selectedIconKey = uiState.iconKey,
                        onIconSelect = onIconSelect,
                        iconColorArgb = uiState.iconColorArgb,
                        onIconColorSelect = onIconColorSelect,
                        showSeparateColorsToggle = true,
                        isSeparateColors = uiState.isSeparateColors,
                        onSeparateColorsToggle = onSeparateColorsToggle
                    )
                }
            }
        }
    }
}
