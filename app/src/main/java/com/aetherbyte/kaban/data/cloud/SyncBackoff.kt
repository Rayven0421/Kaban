package com.aetherbyte.kaban.data.cloud

object SyncBackoff {
    fun nextDelayMs(failureCount: Int): Long {
        if (failureCount <= 0) return 2000L
        val shift = failureCount.coerceAtMost(10)
        val delay = 2000L * (1L shl shift)
        return minOf(delay, 300_000L)
    }
}
