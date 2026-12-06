package com.aetherbyte.kaban.core.designsystem.adaptive

enum class LayoutWidth {
    COMPACT,
    MEDIUM,
    EXPANDED
}

enum class LayoutHeight {
    COMPACT,
    MEDIUM,
    EXPANDED
}

enum class NavigationStyle {
    FLOATING_BAR,
    RAIL,
    SIDEBAR
}

enum class EditorPresentation {
    FULL_SCREEN,
    CENTERED_CARD
}

object LayoutRules {
    fun widthClass(widthDp: Int): LayoutWidth = when {
        widthDp < 600 -> LayoutWidth.COMPACT
        widthDp < 840 -> LayoutWidth.MEDIUM
        else -> LayoutWidth.EXPANDED
    }

    fun heightClass(heightDp: Int): LayoutHeight = when {
        heightDp < 480 -> LayoutHeight.COMPACT
        heightDp < 900 -> LayoutHeight.MEDIUM
        else -> LayoutHeight.EXPANDED
    }

    fun navigationStyle(width: LayoutWidth, height: LayoutHeight): NavigationStyle = when {
        width == LayoutWidth.COMPACT -> NavigationStyle.FLOATING_BAR
        height == LayoutHeight.COMPACT -> NavigationStyle.RAIL
        width == LayoutWidth.MEDIUM -> NavigationStyle.RAIL
        else -> NavigationStyle.SIDEBAR
    }

    fun navigationStyle(widthDp: Int, heightDp: Int): NavigationStyle =
        navigationStyle(widthClass(widthDp), heightClass(heightDp))

    fun editorPresentation(width: LayoutWidth, height: LayoutHeight): EditorPresentation =
        if (width == LayoutWidth.COMPACT && height != LayoutHeight.COMPACT) {
            EditorPresentation.FULL_SCREEN
        } else {
            EditorPresentation.CENTERED_CARD
        }

    fun editorPresentation(widthDp: Int, heightDp: Int): EditorPresentation =
        editorPresentation(widthClass(widthDp), heightClass(heightDp))

    fun dashboardColumns(width: LayoutWidth): Int = when (width) {
        LayoutWidth.COMPACT -> 1
        LayoutWidth.MEDIUM -> 2
        LayoutWidth.EXPANDED -> 12
    }

    fun cardGridColumns(width: LayoutWidth): Int = when (width) {
        LayoutWidth.COMPACT -> 1
        LayoutWidth.MEDIUM -> 2
        LayoutWidth.EXPANDED -> 3
    }

    fun useTwoPaneTransactions(width: LayoutWidth): Boolean =
        width == LayoutWidth.EXPANDED

    fun contentMaxWidthDp(width: LayoutWidth): Int? = when (width) {
        LayoutWidth.COMPACT -> null
        LayoutWidth.MEDIUM -> 840
        LayoutWidth.EXPANDED -> 1200
    }

    fun screenMarginDp(width: LayoutWidth): Int = when (width) {
        LayoutWidth.COMPACT -> 16
        LayoutWidth.MEDIUM -> 24
        LayoutWidth.EXPANDED -> 32
    }

    fun gutterDp(width: LayoutWidth): Int = when (width) {
        LayoutWidth.COMPACT -> 12
        LayoutWidth.MEDIUM -> 16
        LayoutWidth.EXPANDED -> 24
    }
}
