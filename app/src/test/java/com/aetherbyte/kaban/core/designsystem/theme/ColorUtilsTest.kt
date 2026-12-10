package com.aetherbyte.kaban.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorUtilsTest {

    @Test
    fun testFormatHex() {
        val colorArgb = ColorUtils.rgbToArgb(167, 139, 250) // #A78BFA
        val hex = ColorUtils.formatHex(colorArgb)
        assertEquals("#A78BFA", hex)
    }

    @Test
    fun testParseHexValid() {
        val parsed1 = ColorUtils.parseHex("#A78BFA")
        assertNotNull(parsed1)
        val (r1, g1, b1) = ColorUtils.argbToRgb(parsed1!!)
        assertEquals(167, r1)
        assertEquals(139, g1)
        assertEquals(250, b1)

        val parsed2 = ColorUtils.parseHex("FF0000")
        assertNotNull(parsed2)
        val (r2, g2, b2) = ColorUtils.argbToRgb(parsed2!!)
        assertEquals(255, r2)
        assertEquals(0, g2)
        assertEquals(0, b2)
    }

    @Test
    fun testParseHexInvalid() {
        assertNull(ColorUtils.parseHex("XYZ"))
        assertNull(ColorUtils.parseHex("#12345"))
        assertNull(ColorUtils.parseHex(""))
        assertFalse(ColorUtils.isValidHex("invalid"))
        assertTrue(ColorUtils.isValidHex("#123456"))
    }

    @Test
    fun testRgbToArgbAndBack() {
        val argb = ColorUtils.rgbToArgb(100, 150, 200)
        val (r, g, b) = ColorUtils.argbToRgb(argb)
        assertEquals(100, r)
        assertEquals(150, g)
        assertEquals(200, b)
    }

    @Test
    fun testHsvToArgbAndBack() {
        // Red
        val redArgb = ColorUtils.rgbToArgb(255, 0, 0)
        val (hR, sR, vR) = ColorUtils.argbToHsv(redArgb)
        assertEquals(0f, hR, 1f)
        assertEquals(1f, sR, 0.01f)
        assertEquals(1f, vR, 0.01f)

        val reconstructedRed = ColorUtils.hsvToArgb(0f, 1f, 1f)
        val (rR, gR, bR) = ColorUtils.argbToRgb(reconstructedRed)
        assertEquals(255, rR)
        assertEquals(0, gR)
        assertEquals(0, bR)

        // Green
        val greenArgb = ColorUtils.rgbToArgb(0, 255, 0)
        val (hG, sG, vG) = ColorUtils.argbToHsv(greenArgb)
        assertEquals(120f, hG, 1f)
        assertEquals(1f, sG, 0.01f)
        assertEquals(1f, vG, 0.01f)

        // Blue
        val blueArgb = ColorUtils.rgbToArgb(0, 0, 255)
        val (hB, sB, vB) = ColorUtils.argbToHsv(blueArgb)
        assertEquals(240f, hB, 1f)
        assertEquals(1f, sB, 0.01f)
        assertEquals(1f, vB, 0.01f)
    }

    @Test
    fun testLuminanceAndContrastText() {
        val whiteArgb = ColorUtils.rgbToArgb(255, 255, 255)
        val blackArgb = ColorUtils.rgbToArgb(0, 0, 0)

        val whiteLuminance = ColorUtils.calculateLuminance(whiteArgb)
        val blackLuminance = ColorUtils.calculateLuminance(blackArgb)

        assertTrue(whiteLuminance > 0.9)
        assertTrue(blackLuminance < 0.1)

        assertEquals(DarkOnPrimary, ColorUtils.getContrastingTextColor(whiteArgb))
        assertEquals(LightOnPrimary, ColorUtils.getContrastingTextColor(blackArgb))
    }
}
