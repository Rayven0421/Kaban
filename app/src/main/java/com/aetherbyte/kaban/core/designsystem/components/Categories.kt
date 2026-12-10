package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.theme.CategoryPalette as ColorList

object ColorPalette {
    val colors: List<Int> = ColorList.map { it.toArgb() }
}

object IconKeys {
    val map: Map<String, ImageVector> = mapOf(
        "restaurant" to Icons.Outlined.Restaurant,
        "directions_bus" to Icons.Outlined.DirectionsBus,
        "receipt" to Icons.Outlined.Receipt,
        "shopping_bag" to Icons.Outlined.ShoppingBag,
        "health" to Icons.Outlined.LocalHospital,
        "movie" to Icons.Outlined.Movie,
        "school" to Icons.Outlined.School,
        "category" to Icons.Outlined.Category,
        "work" to Icons.Outlined.Work,
        "wallet" to Icons.Outlined.AccountBalanceWallet,
        "store" to Icons.Outlined.Store,
        "card_giftcard" to Icons.Outlined.CardGiftcard,
        "account_balance" to Icons.Outlined.AccountBalance,
        "savings" to Icons.Outlined.Savings,
        "home" to Icons.Outlined.Home,
        "flight" to Icons.Outlined.Flight,
        "pets" to Icons.Outlined.Pets,
        "phone" to Icons.Outlined.Phone,
        "coffee" to Icons.Outlined.Coffee,
        "fitness" to Icons.Outlined.FitnessCenter,
        "laptop" to Icons.Outlined.Laptop,
        "car" to Icons.Outlined.DirectionsCar,
        "gift" to Icons.Outlined.Redeem,
        "star" to Icons.Outlined.Star
    )

    fun iconFor(key: String?): ImageVector = map[key] ?: Icons.Outlined.Category
}

@Composable
fun CategoryIcon(
    iconKey: String,
    colorArgb: Int,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconColorArgb: Int? = null
) {
    val isDark = isSystemInDarkTheme()
    val baseColor = Color(colorArgb)
    val alpha = if (isDark) 0.2f else 0.16f
    val circleColor = baseColor.copy(alpha = alpha)
    val iconTint = if (iconColorArgb != null) Color(iconColorArgb) else baseColor

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(circleColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IconKeys.iconFor(iconKey),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun CategoryChip(
    label: String,
    iconKey: String,
    colorArgb: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconColorArgb: Int? = null
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = backgroundColor,
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .border(width = if (selected) 2.dp else 0.dp, color = borderColor, shape = MaterialTheme.shapes.small)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CategoryIcon(iconKey = iconKey, colorArgb = colorArgb, iconColorArgb = iconColorArgb, size = 24.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> CategoryPicker(
    items: List<T>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    labelProvider: (T) -> String,
    iconKeyProvider: (T) -> String,
    colorArgbProvider: (T) -> Int,
    idProvider: (T) -> String,
    modifier: Modifier = Modifier,
    iconColorArgbProvider: ((T) -> Int?)? = null
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val id = idProvider(item)
            CategoryChip(
                label = labelProvider(item),
                iconKey = iconKeyProvider(item),
                colorArgb = colorArgbProvider(item),
                iconColorArgb = iconColorArgbProvider?.invoke(item),
                selected = id == selectedId,
                onClick = { onSelect(id) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPaletteGrid(
    selectedColorArgb: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ColorPalette.colors.forEach { colorArgb ->
            val isSelected = colorArgb == selectedColorArgb
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(colorArgb))
                    .clickable { onSelect(colorArgb) }
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconGrid(
    selectedIconKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedColorArgb: Int = ColorPalette.colors[0],
    selectedIconColorArgb: Int? = null
) {
    val isDark = isSystemInDarkTheme()

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconKeys.map.keys.forEach { iconKey ->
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
