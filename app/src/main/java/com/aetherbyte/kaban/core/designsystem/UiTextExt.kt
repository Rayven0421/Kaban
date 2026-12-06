package com.aetherbyte.kaban.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aetherbyte.kaban.core.common.UiText

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Plain -> text
    is UiText.Resource -> stringResource(id, *args.toTypedArray())
}
