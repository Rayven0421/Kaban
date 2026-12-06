package com.aetherbyte.kaban.core.designsystem.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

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

@Preview(showBackground = true)
@Composable
fun TypographyPreview() {
    MaterialTheme(typography = KabanTypography) {
        TypographyPreviewContent()
    }
}
