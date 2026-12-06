package com.aetherbyte.kaban.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class ContrastTest {

    private fun relativeLuminance(color: Color): Double {
        fun transform(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.04045) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        val r = transform(color.red)
        val g = transform(color.green)
        val b = transform(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun contrastRatio(c1: Color, c2: Color): Double {
        val l1 = relativeLuminance(c1)
        val l2 = relativeLuminance(c2)
        val maxL = maxOf(l1, l2)
        val minL = minOf(l1, l2)
        return (maxL + 0.05) / (minL + 0.05)
    }

    private fun assertContrast(name: String, foreground: Color, background: Color, minRatio: Double = 4.5) {
        val ratio = contrastRatio(foreground, background)
        println("Contrast ratio for $name: ${"%.2f".format(ratio)} (min $minRatio)")
        assertTrue(
            "Contrast ratio for $name is ${"%.2f".format(ratio)}, expected >= $minRatio",
            ratio >= minRatio
        )
    }

    @Test
    fun testDarkThemeContrast() {
        println("--- DARK THEME CONTRAST RATIOS ---")
        assertContrast("onSurface / background", DarkOnSurface, DarkBackground)
        assertContrast("onSurface / surface", DarkOnSurface, DarkSurface)
        assertContrast("onSurfaceMuted / surface", DarkOnSurfaceMuted, DarkSurface)
        assertContrast("onSurfaceMuted / surfaceRaised", DarkOnSurfaceMuted, DarkSurfaceRaised)
        assertContrast("primary / surface", DarkPrimary, DarkSurface)
        assertContrast("primary / surfaceRaised", DarkPrimary, DarkSurfaceRaised)
        assertContrast("onPrimary / primary", DarkOnPrimary, DarkPrimary)
        assertContrast("onPrimaryContainer / primaryContainer", DarkOnPrimaryContainer, DarkPrimaryContainer)
        assertContrast("over / surface", DarkError, DarkSurface)
        assertContrast("over / surfaceRaised", DarkError, DarkSurfaceRaised)
        assertContrast("onError / error", DarkOnError, DarkError)
        assertContrast("income / surface", DarkIncome, DarkSurface)
        assertContrast("income / surfaceRaised", DarkIncome, DarkSurfaceRaised)
        assertContrast("savings / surface", DarkSavings, DarkSurface)
        assertContrast("savings / surfaceRaised", DarkSavings, DarkSurfaceRaised)
        assertContrast("warning / surface", DarkWarning, DarkSurface)
        assertContrast("warning / surfaceRaised", DarkWarning, DarkSurfaceRaised)

        assertContrast("outlineStrong / surface", DarkOutlineStrong, DarkSurface, minRatio = 3.0)
        assertContrast("outlineStrong / surfaceRaised", DarkOutlineStrong, DarkSurfaceRaised, minRatio = 3.0)
    }

    @Test
    fun testLightThemeContrast() {
        println("--- LIGHT THEME CONTRAST RATIOS ---")
        assertContrast("onSurface / background", LightOnSurface, LightBackground)
        assertContrast("onSurface / surface", LightOnSurface, LightSurface)
        assertContrast("onSurfaceMuted / surface", LightOnSurfaceMuted, LightSurface)
        assertContrast("onSurfaceMuted / surfaceRaised", LightOnSurfaceMuted, LightSurfaceRaised)
        assertContrast("primary / surface", LightPrimary, LightSurface)
        assertContrast("primary / surfaceRaised", LightPrimary, LightSurfaceRaised)
        assertContrast("onPrimary / primary", LightOnPrimary, LightPrimary)
        assertContrast("onPrimaryContainer / primaryContainer", LightOnPrimaryContainer, LightPrimaryContainer)
        assertContrast("over / surface", LightError, LightSurface)
        assertContrast("over / surfaceRaised", LightError, LightSurfaceRaised)
        assertContrast("onError / error", LightOnError, LightError)
        assertContrast("income / surface", LightIncome, LightSurface)
        assertContrast("income / surfaceRaised", LightIncome, LightSurfaceRaised)
        assertContrast("savings / surface", LightSavings, LightSurface)
        assertContrast("savings / surfaceRaised", LightSavings, LightSurfaceRaised)
        assertContrast("warning / surface", LightWarning, LightSurface)
        assertContrast("warning / surfaceRaised", LightWarning, LightSurfaceRaised)

        assertContrast("outlineStrong / surface", LightOutlineStrong, LightSurface, minRatio = 3.0)
        assertContrast("outlineStrong / surfaceRaised", LightOutlineStrong, LightSurfaceRaised, minRatio = 3.0)
    }
}
