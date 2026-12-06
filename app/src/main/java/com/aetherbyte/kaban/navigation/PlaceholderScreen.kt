package com.aetherbyte.kaban.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.components.EmptyState
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar

@Composable
fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(title = title, onBack = onBack)
        EmptyState(
            icon = Icons.Default.Construction,
            title = title,
            message = stringResource(R.string.placeholder_message),
            modifier = Modifier.weight(1f)
        )
    }
}
