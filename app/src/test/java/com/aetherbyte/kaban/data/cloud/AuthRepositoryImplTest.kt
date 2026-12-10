package com.aetherbyte.kaban.data.cloud

import android.content.Context
import android.content.ContextWrapper
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Provider

class AuthRepositoryImplTest {

    private val unavailableAvailability = object : ContextWrapper(null) {}.let { context ->
        CloudAvailability(context)
    }

    private val throwProvider = Provider<FirebaseAuth> {
        error("FirebaseAuth provider must not be accessed when cloud is unavailable")
    }

    private val context: Context = object : ContextWrapper(null) {}

    private val repository = AuthRepositoryImpl(
        authProvider = throwProvider,
        availability = unavailableAvailability,
        context = context
    )

    @Test
    fun isAvailableReturnsFalseWhenCloudUnavailable() {
        assertFalse(repository.isAvailable)
    }

    @Test
    fun currentUserEmitsNullWhenCloudUnavailable() = runTest {
        assertNull(repository.currentUser.first())
    }

    @Test
    fun signInWithEmailFailsWhenCloudUnavailable() = runTest {
        val result = repository.signInWithEmail("test@example.com", "password")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun registerWithEmailFailsWhenCloudUnavailable() = runTest {
        val result = repository.registerWithEmail("Test", "test@example.com", "password")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun signInWithGoogleTokenFailsWhenCloudUnavailable() = runTest {
        val result = repository.signInWithGoogleToken("id_token")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun signInWithFacebookTokenFailsWhenCloudUnavailable() = runTest {
        val result = repository.signInWithFacebookToken("access_token")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun sendPasswordResetFailsWhenCloudUnavailable() = runTest {
        val result = repository.sendPasswordReset("test@example.com")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun updateDisplayNameFailsWhenCloudUnavailable() = runTest {
        val result = repository.updateDisplayName("New Name")
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun signOutFailsWhenCloudUnavailable() = runTest {
        val result = repository.signOut()
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }

    @Test
    fun deleteAccountFailsWhenCloudUnavailable() = runTest {
        val result = repository.deleteAccount()
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE), (result as AppResult.Failure).error)
    }
}
