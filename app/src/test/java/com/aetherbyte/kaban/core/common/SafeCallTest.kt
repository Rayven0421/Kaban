package com.aetherbyte.kaban.core.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SafeCallTest {

    @Test
    fun safeCall_success_returnsSuccess() = runTest {
        val result = safeCall { "hello" }
        assertTrue(result is AppResult.Success)
        assertEquals("hello", (result as AppResult.Success).value)
    }

    @Test
    fun safeCall_ioException_returnsStorageFailure() = runTest {
        val result = safeCall<String> { throw IOException("Disk error") }
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Storage, (result as AppResult.Failure).error)
    }

    @Test
    fun safeCall_illegalStateException_returnsUnknownFailure() = runTest {
        val result = safeCall<String> { throw IllegalStateException("Unexpected state") }
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Unknown, (result as AppResult.Failure).error)
    }

    @Test(expected = CancellationException::class)
    fun safeCall_cancellationException_isRethrown() = runTest {
        safeCall<String> { throw CancellationException("Job cancelled") }
    }
}
