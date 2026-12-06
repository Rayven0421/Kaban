package com.aetherbyte.kaban.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.domain.model.ThemeMode

@Composable
fun TypographyPreviewContent() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Display Large (40/48)", style = KabanTypography.displayLarge)
        Text(text = "Display Medium (48/56)", style = KabanTypography.displayMedium)
        Text(text = "Headline Medium (28/36)", style = KabanTypography.headlineMedium)
        Text(text = "Headline Small (24/32)", style = KabanTypography.headlineSmall)
        Text(text = "Title Large (20/28)", style = KabanTypography.titleLarge)
        Text(text = "Title Medium (16/24)", style = KabanTypography.titleMedium)
        Text(text = "Body Large (16/24)", style = KabanTypography.bodyLarge)
        Text(text = "Body Medium (14/20)", style = KabanTypography.bodyMedium)
        Text(text = "Label Large (14/20)", style = KabanTypography.labelLarge)
        Text(text = "Label Medium (12/16)", style = KabanTypography.labelMedium)
        Text(text = "Label Small (11/16)", style = KabanTypography.labelSmall)
        Text(
            text = "Tabular Amount: ₱1,234,567.89",
            style = KabanTypography.bodyLarge.withTabularFigures()
        )
    }
}

@Composable
fun PaletteSwatchPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("Theme Palette Swatches", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        SwatchRow("Background", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.onBackground)
        SwatchRow("Surface", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface)
        SwatchRow("Surface Raised", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface)
        SwatchRow("Primary", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
        SwatchRow("Primary Container", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        SwatchRow("Error", MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)

        Spacer(modifier = Modifier.height(12.dp))
        Text("Extended Semantic Colors", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        SwatchRow("Income", KabanTheme.colors.income, MaterialTheme.colorScheme.background)
        SwatchRow("Savings", KabanTheme.colors.savings, MaterialTheme.colorScheme.background)
        SwatchRow("Warning", KabanTheme.colors.warning, MaterialTheme.colorScheme.background)
        SwatchRow("Ember", KabanTheme.colors.ember, Color.White)

        Spacer(modifier = Modifier.height(12.dp))
        Text("Category Palette", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Row {
            CategoryPalette.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(color, shape = KabanShapes.small)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
        }
    }
}

@Composable
private fun SwatchRow(label: String, color: Color, textColor: Color) {
    Surface(
        color = color,
        shape = KabanShapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(text = label, color = textColor, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(name = "Dark Theme Swatches", showBackground = true)
@Composable
fun DarkPalettePreview() {
    KabanTheme(themeMode = ThemeMode.DARK) {
        PaletteSwatchPreview()
    }
}

@Preview(name = "Light Theme Swatches", showBackground = true)
@Composable
fun LightPalettePreview() {
    KabanTheme(themeMode = ThemeMode.LIGHT) {
        PaletteSwatchPreview()
    }
}

@Preview(showBackground = true)
@Composable
fun TypographyPreview() {
    KabanTheme {
        TypographyPreviewContent()
    }
}
