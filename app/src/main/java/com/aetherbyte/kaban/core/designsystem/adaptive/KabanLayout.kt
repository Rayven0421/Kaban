package com.aetherbyte.kaban.core.designsystem.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

data class KabanLayout(
    val widthClass: LayoutWidth,
    val heightClass: LayoutHeight
) {
    val navigationStyle: NavigationStyle
        get() = LayoutRules.navigationStyle(widthClass, heightClass)

    val editorPresentation: EditorPresentation
        get() = LayoutRules.editorPresentation(widthClass, heightClass)

    val dashboardColumns: Int
        get() = LayoutRules.dashboardColumns(widthClass)

    val cardGridColumns: Int
        get() = LayoutRules.cardGridColumns(widthClass)

    val useTwoPaneTransactions: Boolean
        get() = LayoutRules.useTwoPaneTransactions(widthClass)

    val contentMaxWidthDp: Int?
        get() = LayoutRules.contentMaxWidthDp(widthClass)

    val screenMarginDp: Int
        get() = LayoutRules.screenMarginDp(widthClass)

    val gutterDp: Int
        get() = LayoutRules.gutterDp(widthClass)
}

val LocalKabanLayoutOverride = compositionLocalOf<KabanLayout?> { null }

@Composable
fun rememberKabanLayout(): KabanLayout {
    val override = LocalKabanLayoutOverride.current
    if (override != null) return override

    val configuration = LocalConfiguration.current
    val widthClass = LayoutRules.widthClass(configuration.screenWidthDp)
    val heightClass = LayoutRules.heightClass(configuration.screenHeightDp)

    return remember(widthClass, heightClass) {
        KabanLayout(widthClass, heightClass)
    }
}
