package com.aetherbyte.kaban.data.cloud

import org.junit.Assert.assertEquals
import org.junit.Test

class SyncBackoffTest {

    @Test
    fun testNextDelayMs() {
        assertEquals(2000L, SyncBackoff.nextDelayMs(0))
        assertEquals(4000L, SyncBackoff.nextDelayMs(1))
        assertEquals(8000L, SyncBackoff.nextDelayMs(2))
        assertEquals(16000L, SyncBackoff.nextDelayMs(3))
        assertEquals(256000L, SyncBackoff.nextDelayMs(7))
        assertEquals(300000L, SyncBackoff.nextDelayMs(8))
        assertEquals(300000L, SyncBackoff.nextDelayMs(20))
    }
}
