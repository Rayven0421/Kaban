package com.aetherbyte.kaban.data.cloud

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncSchedulerTest {

    @Test
    fun testShouldSchedule() {
        // Pending > 0, signed in, available -> true
        assertTrue(SyncSchedulerLogic.shouldSchedule(pendingCount = 5, isSignedIn = true, isAvailable = true))

        // Pending == 0 -> false
        assertFalse(SyncSchedulerLogic.shouldSchedule(pendingCount = 0, isSignedIn = true, isAvailable = true))

        // Not signed in -> false
        assertFalse(SyncSchedulerLogic.shouldSchedule(pendingCount = 5, isSignedIn = false, isAvailable = true))

        // Cloud unavailable -> false
        assertFalse(SyncSchedulerLogic.shouldSchedule(pendingCount = 5, isSignedIn = true, isAvailable = false))
    }
}
