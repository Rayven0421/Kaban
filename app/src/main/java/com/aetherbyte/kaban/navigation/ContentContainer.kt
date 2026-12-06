package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.adaptive.KabanLayout

@Composable
fun ContentContainer(
    layout: KabanLayout,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val margin = layout.screenMarginDp.dp
    val maxWidth = layout.contentMaxWidthDp?.dp

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (maxWidth != null) {
                        Modifier.widthIn(max = maxWidth)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                )
                .padding(horizontal = margin)
        ) {
            content()
        }
    }
}
