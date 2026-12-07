package com.aetherbyte.kaban.core.designsystem.charts

import com.aetherbyte.kaban.domain.model.CategoryTotal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DonutSlicesTest {

    @Test
    fun testFixtureCategories() {
        val total = 236050L
        val slices = listOf(
            CategoryTotal("1", "Bills", 0, "receipt", 150000L, 1),
            CategoryTotal("2", "Food", 0, "restaurant", 66050L, 1),
            CategoryTotal("3", "Transport", 0, "car", 20000L, 1)
        )
        val result = buildDonutSlices(total, slices, "Other")
        assertEquals(3, result.size)
        assertEquals("Bills", result[0].label)
        assertEquals(0.6355f, result[0].fraction, 0.001f)
        assertEquals("Food", result[1].label)
        assertEquals(0.2798f, result[1].fraction, 0.001f)
        assertEquals("Transport", result[2].label)
        assertEquals(0.0847f, result[2].fraction, 0.001f)
    }

    @Test
    fun testEightEqualCategories() {
        val total = 8000L
        val slices = (1..8).map { i ->
            CategoryTotal("$i", "Cat $i", 0, "category", 1000L, 1)
        }
        val result = buildDonutSlices(total, slices, "Other")
        assertEquals(7, result.size) // 6 top + 1 "Other"
        assertEquals("Other", result.last().label)
        assertEquals(2000L, result.last().amountMinor)
    }

    @Test
    fun testUnderThreePercentMergesIntoOther() {
        val total = 100000L
        val slices = listOf(
            CategoryTotal("1", "Big", 0, "receipt", 98000L, 1),
            CategoryTotal("2", "Tiny", 0, "category", 2000L, 1) // 2% < 3%
        )
        val result = buildDonutSlices(total, slices, "Other")
        assertEquals(2, result.size)
        assertEquals("Other", result[1].label)
        assertEquals(2000L, result[1].amountMinor)
    }

    @Test
    fun testZeroTotalReturnsEmpty() {
        val result = buildDonutSlices(0L, emptyList(), "Other")
        assertTrue(result.isEmpty())
    }
}
