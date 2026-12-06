package com.aetherbyte.kaban.core.designsystem.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutRulesTest {

    @Test
    fun testWidthClassBreakpoints() {
        assertEquals(LayoutWidth.COMPACT, LayoutRules.widthClass(599))
        assertEquals(LayoutWidth.MEDIUM, LayoutRules.widthClass(600))
        assertEquals(LayoutWidth.MEDIUM, LayoutRules.widthClass(839))
        assertEquals(LayoutWidth.EXPANDED, LayoutRules.widthClass(840))
    }

    @Test
    fun testHeightClassBreakpoints() {
        assertEquals(LayoutHeight.COMPACT, LayoutRules.heightClass(479))
        assertEquals(LayoutHeight.MEDIUM, LayoutRules.heightClass(480))
        assertEquals(LayoutHeight.MEDIUM, LayoutRules.heightClass(899))
        assertEquals(LayoutHeight.EXPANDED, LayoutRules.heightClass(900))
    }

    @Test
    fun testNavigationStyle() {
        // navigationStyle(COMPACT, any) -> FLOATING_BAR
        assertEquals(
            NavigationStyle.FLOATING_BAR,
            LayoutRules.navigationStyle(LayoutWidth.COMPACT, LayoutHeight.COMPACT)
        )
        assertEquals(
            NavigationStyle.FLOATING_BAR,
            LayoutRules.navigationStyle(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
        )
        assertEquals(
            NavigationStyle.FLOATING_BAR,
            LayoutRules.navigationStyle(LayoutWidth.COMPACT, LayoutHeight.EXPANDED)
        )

        // navigationStyle(MEDIUM, COMPACT), (EXPANDED, COMPACT), (MEDIUM, MEDIUM) -> RAIL
        assertEquals(
            NavigationStyle.RAIL,
            LayoutRules.navigationStyle(LayoutWidth.MEDIUM, LayoutHeight.COMPACT)
        )
        assertEquals(
            NavigationStyle.RAIL,
            LayoutRules.navigationStyle(LayoutWidth.EXPANDED, LayoutHeight.COMPACT)
        )
        assertEquals(
            NavigationStyle.RAIL,
            LayoutRules.navigationStyle(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
        )
        assertEquals(
            NavigationStyle.RAIL,
            LayoutRules.navigationStyle(LayoutWidth.MEDIUM, LayoutHeight.EXPANDED)
        )

        // navigationStyle(EXPANDED, MEDIUM) and (EXPANDED, EXPANDED) -> SIDEBAR
        assertEquals(
            NavigationStyle.SIDEBAR,
            LayoutRules.navigationStyle(LayoutWidth.EXPANDED, LayoutHeight.MEDIUM)
        )
        assertEquals(
            NavigationStyle.SIDEBAR,
            LayoutRules.navigationStyle(LayoutWidth.EXPANDED, LayoutHeight.EXPANDED)
        )
    }

    @Test
    fun testEditorPresentation() {
        // (COMPACT, MEDIUM) -> FULL_SCREEN
        assertEquals(
            EditorPresentation.FULL_SCREEN,
            LayoutRules.editorPresentation(LayoutWidth.COMPACT, LayoutHeight.MEDIUM)
        )
        assertEquals(
            EditorPresentation.FULL_SCREEN,
            LayoutRules.editorPresentation(LayoutWidth.COMPACT, LayoutHeight.EXPANDED)
        )

        // (COMPACT, COMPACT), (MEDIUM, any), (EXPANDED, any) -> CENTERED_CARD
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.COMPACT, LayoutHeight.COMPACT)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.MEDIUM, LayoutHeight.COMPACT)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.MEDIUM, LayoutHeight.MEDIUM)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.MEDIUM, LayoutHeight.EXPANDED)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.EXPANDED, LayoutHeight.COMPACT)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.EXPANDED, LayoutHeight.MEDIUM)
        )
        assertEquals(
            EditorPresentation.CENTERED_CARD,
            LayoutRules.editorPresentation(LayoutWidth.EXPANDED, LayoutHeight.EXPANDED)
        )
    }

    @Test
    fun testDashboardColumns() {
        assertEquals(1, LayoutRules.dashboardColumns(LayoutWidth.COMPACT))
        assertEquals(2, LayoutRules.dashboardColumns(LayoutWidth.MEDIUM))
        assertEquals(12, LayoutRules.dashboardColumns(LayoutWidth.EXPANDED))
    }

    @Test
    fun testCardGridColumns() {
        assertEquals(1, LayoutRules.cardGridColumns(LayoutWidth.COMPACT))
        assertEquals(2, LayoutRules.cardGridColumns(LayoutWidth.MEDIUM))
        assertEquals(3, LayoutRules.cardGridColumns(LayoutWidth.EXPANDED))
    }

    @Test
    fun testScreenMarginDpAndGutterDp() {
        assertEquals(16, LayoutRules.screenMarginDp(LayoutWidth.COMPACT))
        assertEquals(24, LayoutRules.screenMarginDp(LayoutWidth.MEDIUM))
        assertEquals(32, LayoutRules.screenMarginDp(LayoutWidth.EXPANDED))

        assertEquals(12, LayoutRules.gutterDp(LayoutWidth.COMPACT))
        assertEquals(16, LayoutRules.gutterDp(LayoutWidth.MEDIUM))
        assertEquals(24, LayoutRules.gutterDp(LayoutWidth.EXPANDED))
    }

    @Test
    fun testContentMaxWidthDp() {
        assertNull(LayoutRules.contentMaxWidthDp(LayoutWidth.COMPACT))
        assertEquals(840, LayoutRules.contentMaxWidthDp(LayoutWidth.MEDIUM))
        assertEquals(1200, LayoutRules.contentMaxWidthDp(LayoutWidth.EXPANDED))
    }

    @Test
    fun testUseTwoPaneTransactions() {
        assertFalse(LayoutRules.useTwoPaneTransactions(LayoutWidth.COMPACT))
        assertFalse(LayoutRules.useTwoPaneTransactions(LayoutWidth.MEDIUM))
        assertTrue(LayoutRules.useTwoPaneTransactions(LayoutWidth.EXPANDED))
    }
}
