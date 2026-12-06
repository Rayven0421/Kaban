package com.aetherbyte.kaban.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class MeterStateTest {

    @Test
    fun testMeterStateFor() {
        assertEquals(MeterState.NORMAL, meterStateFor(0.0))
        assertEquals(MeterState.NORMAL, meterStateFor(0.5))
        assertEquals(MeterState.WARNING, meterStateFor(0.8))
        assertEquals(MeterState.WARNING, meterStateFor(0.99))
        assertEquals(MeterState.WARNING, meterStateFor(1.0))
        assertEquals(MeterState.OVER, meterStateFor(1.01))
        assertEquals(MeterState.OVER, meterStateFor(1.5))
    }
}
