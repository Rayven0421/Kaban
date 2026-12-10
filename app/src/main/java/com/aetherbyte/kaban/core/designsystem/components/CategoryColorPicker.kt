package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.ColorUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryColorPicker(
    selectedColorArgb: Int,
    onColorSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    defaultColorArgb: Int = ColorPalette.colors[0]
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { showDialog = true },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(selectedColorArgb))
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                    )
                    Column {
                        Text(
                            text = ColorUtils.formatHex(selectedColorArgb),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.color_picker_custom),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { showDialog = true }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ColorLens,
                        contentDescription = stringResource(R.string.color_picker_custom),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ColorPalette.colors.forEach { colorArgb ->
                val isSelected = colorArgb == selectedColorArgb
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(colorArgb))
                        .clickable { onColorSelect(colorArgb) }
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
                            tint = ColorUtils.getContrastingTextColor(colorArgb),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        CategoryColorPickerDialog(
            initialColorArgb = selectedColorArgb,
            defaultColorArgb = defaultColorArgb,
            onColorSelected = { color ->
                onColorSelect(color)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryColorPickerDialog(
    initialColorArgb: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit,
    defaultColorArgb: Int = ColorPalette.colors[0]
) {
    val (initH, initS, initV) = remember(initialColorArgb) { ColorUtils.argbToHsv(initialColorArgb) }
    var currentHue by remember { mutableFloatStateOf(initH) }
    var currentSat by remember { mutableFloatStateOf(initS) }
    var currentVal by remember { mutableFloatStateOf(initV) }

    val currentArgb = remember(currentHue, currentSat, currentVal) {
        ColorUtils.hsvToArgb(currentHue, currentSat, currentVal)
    }

    var hexInput by remember(currentArgb) { mutableStateOf(ColorUtils.formatHex(currentArgb)) }
    var isHexError by remember { mutableStateOf(false) }

    fun updateFromArgb(argb: Int) {
        val (h, s, v) = ColorUtils.argbToHsv(argb)
        currentHue = h
        currentSat = s
        currentVal = v
        hexInput = ColorUtils.formatHex(argb)
        isHexError = false
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.color_picker_title),
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .background(Color(initialColorArgb)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ColorUtils.formatHex(initialColorArgb),
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorUtils.getContrastingTextColor(initialColorArgb)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .background(Color(currentArgb)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ColorUtils.formatHex(currentArgb),
                            style = MaterialTheme.typography.labelLarge,
                            color = ColorUtils.getContrastingTextColor(currentArgb)
                        )
                    }
                }

                HsvSaturationValueBox(
                    hue = currentHue,
                    saturation = currentSat,
                    value = currentVal,
                    onSatValChange = { s, v ->
                        currentSat = s
                        currentVal = v
                        hexInput = ColorUtils.formatHex(ColorUtils.hsvToArgb(currentHue, s, v))
                        isHexError = false
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.color_picker_hue),
                        style = MaterialTheme.typography.labelMedium
                    )
                    HueSpectrumSlider(
                        hue = currentHue,
                        onHueChange = { h ->
                            currentHue = h
                            hexInput = ColorUtils.formatHex(ColorUtils.hsvToArgb(h, currentSat, currentVal))
                            isHexError = false
                        }
                    )
                }

                val (r, g, b) = remember(currentArgb) { ColorUtils.argbToRgb(currentArgb) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.color_picker_rgb),
                        style = MaterialTheme.typography.labelMedium
                    )
                    RgbSliderRow(
                        label = stringResource(R.string.color_picker_red),
                        value = r,
                        onValueChange = { newR -> updateFromArgb(ColorUtils.rgbToArgb(newR, g, b)) }
                    )
                    RgbSliderRow(
                        label = stringResource(R.string.color_picker_green),
                        value = g,
                        onValueChange = { newG -> updateFromArgb(ColorUtils.rgbToArgb(r, newG, b)) }
                    )
                    RgbSliderRow(
                        label = stringResource(R.string.color_picker_blue),
                        value = b,
                        onValueChange = { newB -> updateFromArgb(ColorUtils.rgbToArgb(r, g, newB)) }
                    )
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { text ->
                        hexInput = text
                        val parsed = ColorUtils.parseHex(text)
                        if (parsed != null) {
                            val (h, s, v) = ColorUtils.argbToHsv(parsed)
                            currentHue = h
                            currentSat = s
                            currentVal = v
                            isHexError = false
                        } else {
                            isHexError = text.isNotBlank() && text.length > 1
                        }
                    },
                    label = { Text(stringResource(R.string.color_picker_hex)) },
                    isError = isHexError,
                    supportingText = {
                        if (isHexError) {
                            Text(stringResource(R.string.color_picker_invalid_hex))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.color_picker_preset),
                        style = MaterialTheme.typography.labelMedium
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorPalette.colors.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(color))
                                    .clickable { updateFromArgb(color) }
                                    .border(
                                        width = if (color == currentArgb) 2.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KabanTextButton(
                        text = stringResource(R.string.color_picker_reset),
                        onClick = { updateFromArgb(defaultColorArgb) }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KabanSecondaryButton(
                            text = stringResource(R.string.action_cancel),
                            onClick = onDismiss
                        )
                        KabanPrimaryButton(
                            text = stringResource(R.string.color_picker_select),
                            onClick = { onColorSelected(currentArgb) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HsvSaturationValueBox(
    hue: Float,
    saturation: Float,
    value: Float,
    onSatValChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pureHueColor = remember(hue) { Color.hsv(hue, 1f, 1f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val sat = (offset.x / size.width).coerceIn(0f, 1f)
                    val valVal = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                    onSatValChange(sat, valVal)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    val sat = (change.position.x / size.width).coerceIn(0f, 1f)
                    val valVal = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                    onSatValChange(sat, valVal)
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.White, pureHueColor)
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black)
                )
            )

            val handleX = saturation * size.width
            val handleY = (1f - value) * size.height

            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(handleX, handleY)
            )
            drawCircle(
                color = Color.Black,
                radius = 10.dp.toPx(),
                center = Offset(handleX, handleY)
            )
            drawCircle(
                color = Color.hsv(hue, saturation, value),
                radius = 8.dp.toPx(),
                center = Offset(handleX, handleY)
            )
        }
    }
}

@Composable
private fun HueSpectrumSlider(
    hue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val spectrumColors = remember {
        listOf(
            Color.hsv(0f, 1f, 1f),
            Color.hsv(60f, 1f, 1f),
            Color.hsv(120f, 1f, 1f),
            Color.hsv(180f, 1f, 1f),
            Color.hsv(240f, 1f, 1f),
            Color.hsv(300f, 1f, 1f),
            Color.hsv(360f, 1f, 1f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(CircleShape)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val newHue = ((offset.x / size.width) * 360f).coerceIn(0f, 360f)
                    onHueChange(newHue)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val newHue = ((change.position.x / size.width) * 360f).coerceIn(0f, 360f)
                    onHueChange(newHue)
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.horizontalGradient(colors = spectrumColors)
            )

            val handleX = (hue / 360f) * size.width

            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(handleX, size.height / 2f)
            )
            drawCircle(
                color = Color.Black,
                radius = 10.dp.toPx(),
                center = Offset(handleX, size.height / 2f)
            )
            drawCircle(
                color = Color.hsv(hue, 1f, 1f),
                radius = 8.dp.toPx(),
                center = Offset(handleX, size.height / 2f)
            )
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(16.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(32.dp)
        )
    }
}
