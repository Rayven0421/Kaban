package com.aetherbyte.kaban.feature.categories.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.components.CategoryChip
import com.aetherbyte.kaban.core.designsystem.components.CategoryColorPicker
import com.aetherbyte.kaban.core.designsystem.components.CategoryIcon
import com.aetherbyte.kaban.core.designsystem.components.EditorContainer
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.IconGrid
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.theme.ColorUtils

@Composable
fun CategoryEditorScreen(
    uiState: CategoryEditorUiState,
    onNameChange: (String) -> Unit,
    onColorSelect: (Int) -> Unit,
    onIconSelect: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onIconColorSelect: (Int) -> Unit = {},
    onSeparateColorsToggle: (Boolean) -> Unit = {}
) {
    val title = if (uiState.isEditMode) stringResource(R.string.editor_category_title_edit) else stringResource(R.string.editor_category_title_new)
    val effectiveIconColor = if (uiState.isSeparateColors) uiState.iconColorArgb else null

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

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.editor_category_preview),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CategoryIcon(
                                iconKey = uiState.iconKey,
                                colorArgb = uiState.colorArgb,
                                iconColorArgb = effectiveIconColor,
                                size = 48.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = uiState.name.ifBlank { stringResource(R.string.editor_category_name) },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (uiState.name.isNotBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (effectiveIconColor != null) {
                                        "${ColorUtils.formatHex(uiState.colorArgb)} · ${ColorUtils.formatHex(effectiveIconColor)}"
                                    } else {
                                        ColorUtils.formatHex(uiState.colorArgb)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            CategoryChip(
                                label = uiState.name.ifBlank { stringResource(R.string.editor_category_name) },
                                iconKey = uiState.iconKey,
                                colorArgb = uiState.colorArgb,
                                iconColorArgb = effectiveIconColor,
                                selected = true,
                                onClick = {}
                            )
                        }
                    }
                }

                KabanTextField(
                    value = uiState.name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.editor_category_name),
                    error = nameError,
                    maxLength = 40
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.editor_category_separate_colors),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = uiState.isSeparateColors,
                            onCheckedChange = onSeparateColorsToggle
                        )
                    }
                }

                if (!uiState.isSeparateColors) {
                    Text(
                        text = stringResource(R.string.editor_category_colour),
                        style = MaterialTheme.typography.titleSmall
                    )
                    CategoryColorPicker(
                        selectedColorArgb = uiState.colorArgb,
                        onColorSelect = onColorSelect
                    )
                } else {
                    Text(
                        text = stringResource(R.string.editor_category_bg_colour),
                        style = MaterialTheme.typography.titleSmall
                    )
                    CategoryColorPicker(
                        selectedColorArgb = uiState.colorArgb,
                        onColorSelect = onColorSelect
                    )

                    Text(
                        text = stringResource(R.string.editor_category_icon_colour),
                        style = MaterialTheme.typography.titleSmall
                    )
                    CategoryColorPicker(
                        selectedColorArgb = uiState.iconColorArgb ?: uiState.colorArgb,
                        onColorSelect = onIconColorSelect
                    )
                }

                Text(
                    text = stringResource(R.string.editor_category_icon),
                    style = MaterialTheme.typography.titleSmall
                )
                IconGrid(
                    selectedIconKey = uiState.iconKey,
                    onSelect = onIconSelect,
                    selectedColorArgb = uiState.colorArgb,
                    selectedIconColorArgb = effectiveIconColor
                )
            }
        }
    }
}
