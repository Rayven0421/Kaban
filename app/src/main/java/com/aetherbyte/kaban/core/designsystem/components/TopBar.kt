package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.NavigationStyle
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout

val LocalOnOpenMore = staticCompositionLocalOf<() -> Unit> {
    error("No LocalOnOpenMore provided")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KabanTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val layout = rememberKabanLayout()
    val titleStyle = if (layout.widthClass == LayoutWidth.COMPACT) {
        MaterialTheme.typography.titleLarge
    } else {
        MaterialTheme.typography.headlineMedium
    }

    TopAppBar(
        title = {
            Text(
                text = title,
                style = titleStyle
            )
        },
        modifier = modifier.height(64.dp),
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.top_bar_back)
                    )
                }
            }
        },
        actions = {
            actions()
            if (onBack == null && layout.navigationStyle == NavigationStyle.FLOATING_BAR) {
                val onOpenMore = LocalOnOpenMore.current
                IconButton(
                    onClick = onOpenMore,
                    modifier = Modifier.testTag("nav_more")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.nav_more)
                    )
                }
            }
        }
    )
}
