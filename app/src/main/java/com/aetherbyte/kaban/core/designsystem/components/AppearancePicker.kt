package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearancePicker(
    selectedColorArgb: Int,
    onColorSelect: (Int) -> Unit,
    selectedIconKey: String,
    onIconSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    iconColorArgb: Int? = null,
    onIconColorSelect: ((Int) -> Unit)? = null,
    showSeparateColorsToggle: Boolean = false,
    isSeparateColors: Boolean = false,
    onSeparateColorsToggle: ((Boolean) -> Unit)? = null
) {
    var iconSearchQuery by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showSeparateColorsToggle && onSeparateColorsToggle != null) {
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
                    Switch(
                        checked = isSeparateColors,
                        onCheckedChange = onSeparateColorsToggle
                    )
                }
            }
        }

        if (!isSeparateColors) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_category_colour),
                    style = MaterialTheme.typography.titleSmall
                )
                CategoryColorPicker(
                    selectedColorArgb = selectedColorArgb,
                    onColorSelect = onColorSelect
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.editor_category_bg_colour),
                    style = MaterialTheme.typography.titleSmall
                )
                CategoryColorPicker(
                    selectedColorArgb = selectedColorArgb,
                    onColorSelect = onColorSelect
                )

                Text(
                    text = stringResource(R.string.editor_category_icon_colour),
                    style = MaterialTheme.typography.titleSmall
                )
                CategoryColorPicker(
                    selectedColorArgb = iconColorArgb ?: selectedColorArgb,
                    onColorSelect = onIconColorSelect ?: {}
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.editor_category_icon),
                style = MaterialTheme.typography.titleSmall
            )

            OutlinedTextField(
                value = iconSearchQuery,
                onValueChange = { iconSearchQuery = it },
                placeholder = { Text(stringResource(R.string.appearance_search_icons)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            SearchableIconGrid(
                selectedIconKey = selectedIconKey,
                onSelect = onIconSelect,
                selectedColorArgb = selectedColorArgb,
                selectedIconColorArgb = if (isSeparateColors) iconColorArgb else null,
                searchQuery = iconSearchQuery
            )
        }
    }
}

@Composable
fun SearchableIconGrid(
    selectedIconKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedColorArgb: Int = ColorPalette.colors[0],
    selectedIconColorArgb: Int? = null,
    searchQuery: String = ""
) {
    val filteredIcons = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            IconKeys.map.keys.toList()
        } else {
            IconKeys.map.keys.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
        }
    }

    if (filteredIcons.isEmpty()) {
        Text(
            text = stringResource(R.string.appearance_no_icons_found),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    } else {
        CustomFilteredIconGrid(
            iconKeys = filteredIcons,
            selectedIconKey = selectedIconKey,
            onSelect = onSelect,
            modifier = modifier,
            selectedColorArgb = selectedColorArgb,
            selectedIconColorArgb = selectedIconColorArgb
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CustomFilteredIconGrid(
    iconKeys: List<String>,
    selectedIconKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedColorArgb: Int = ColorPalette.colors[0],
    selectedIconColorArgb: Int? = null
) {
    val isDark = isSystemInDarkTheme()

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        iconKeys.forEach { iconKey ->
            val isSelected = iconKey == selectedIconKey
            val categoryColor = Color(selectedColorArgb)
            val customIconColor = selectedIconColorArgb?.let { Color(it) }

            val containerColor = if (isSelected) {
                categoryColor.copy(alpha = if (isDark) 0.25f else 0.2f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }

            val iconTint = if (isSelected) {
                customIconColor ?: categoryColor
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            val borderColor = if (isSelected) {
                categoryColor
            } else {
                Color.Transparent
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onSelect(iconKey) },
                shape = MaterialTheme.shapes.small,
                color = containerColor
            ) {
                Box(
                    modifier = Modifier
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = borderColor,
                            shape = MaterialTheme.shapes.small
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IconKeys.iconFor(iconKey),
                        contentDescription = iconKey,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
