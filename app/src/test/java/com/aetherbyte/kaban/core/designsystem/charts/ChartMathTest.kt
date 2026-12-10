package com.aetherbyte.kaban.core.designsystem.charts

import org.junit.Assert.assertEquals
import org.junit.Test

class ChartMathTest {

    @Test
    fun testNiceMaxValues() {
        assertEquals(1L, ChartMath.niceMax(0L))
        assertEquals(1L, ChartMath.niceMax(1L))
        assertEquals(5L, ChartMath.niceMax(3L))
        assertEquals(10L, ChartMath.niceMax(6L))
        assertEquals(200L, ChartMath.niceMax(120L))
        assertEquals(500L, ChartMath.niceMax(250L))
        assertEquals(1000L, ChartMath.niceMax(501L))
        assertEquals(200000L, ChartMath.niceMax(150000L))
    }

    @Test
    fun testAxisTicks() {
        val ticksZero = ChartMath.axisTicks(0L)
        assertEquals(listOf(0L, 0L, 1L), ticksZero)

        val ticks1000 = ChartMath.axisTicks(1000L)
        assertEquals(listOf(0L, 500L, 1000L), ticks1000)

        val ticks150k = ChartMath.axisTicks(150000L) // niceMax is 200000L
        assertEquals(listOf(0L, 100000L, 200000L), ticks150k)
    }
}
