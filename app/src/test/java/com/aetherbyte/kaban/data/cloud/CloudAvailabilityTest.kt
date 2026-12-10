package com.aetherbyte.kaban.data.cloud

import android.content.ContextWrapper
import org.junit.Assert.assertFalse
import org.junit.Test

class CloudAvailabilityTest {

    @Test
    fun isAvailableReturnsFalseWhenNoFirebaseAppInitialized() {
        val context = object : ContextWrapper(null) {}
        val cloudAvailability = CloudAvailability(context)
        assertFalse(cloudAvailability.isAvailable)
    }
}
