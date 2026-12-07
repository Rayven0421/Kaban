package com.aetherbyte.kaban.feature.categories.editor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.components.*

@Composable
fun CategoryEditorScreen(
    uiState: CategoryEditorUiState,
    onNameChange: (String) -> Unit,
    onColorSelect: (Int) -> Unit,
    onIconSelect: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = if (uiState.isEditMode) stringResource(R.string.editor_category_title_edit) else stringResource(R.string.editor_category_title_new)

    EditorContainer(
        title = title,
        onClose = onClose,
        modifier = modifier,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KabanSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onClose,
                    modifier = Modifier.weight(1f)
                )
                KabanPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = onSave,
                    loading = uiState.isSaving,
                    modifier = Modifier.weight(1f)
                )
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
                val nameError: UiText? = uiState.issue?.toUiText() ?: uiState.generalError

                KabanTextField(
                    value = uiState.name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.editor_category_name),
                    error = nameError,
                    maxLength = 40
                )

                Text(
                    text = stringResource(R.string.editor_category_colour),
                    style = MaterialTheme.typography.titleSmall
                )
                ColorPaletteGrid(
                    selectedColorArgb = uiState.colorArgb,
                    onSelect = onColorSelect
                )

                Text(
                    text = stringResource(R.string.editor_category_icon),
                    style = MaterialTheme.typography.titleSmall
                )
                IconGrid(
                    selectedIconKey = uiState.iconKey,
                    onSelect = onIconSelect
                )
            }
        }
    }
}
