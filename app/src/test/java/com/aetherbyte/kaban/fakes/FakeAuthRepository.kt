package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.AuthUser
import com.aetherbyte.kaban.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository(
    override var isAvailable: Boolean = true,
    initialUser: AuthUser? = null
) : AuthRepository {

    private val _currentUser = MutableStateFlow<AuthUser?>(initialUser)
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    var failNext: AppError? = null

    private fun <T> checkFailure(onSuccess: () -> AppResult<T>): AppResult<T> {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return onSuccess()
    }

    override suspend fun signInWithEmail(email: String, password: String): AppResult<AuthUser> = checkFailure {
        val user = AuthUser(uid = "fake_uid", email = email)
        _currentUser.value = user
        AppResult.Success(user)
    }

    override suspend fun registerWithEmail(name: String, email: String, password: String): AppResult<AuthUser> = checkFailure {
        val user = AuthUser(uid = "fake_uid", displayName = name, email = email)
        _currentUser.value = user
        AppResult.Success(user)
    }

    override suspend fun signInWithGoogleToken(idToken: String): AppResult<AuthUser> = checkFailure {
        val user = AuthUser(uid = "fake_google_uid", displayName = "Google User")
        _currentUser.value = user
        AppResult.Success(user)
    }

    override suspend fun signInWithFacebookToken(accessToken: String): AppResult<AuthUser> = checkFailure {
        val user = AuthUser(uid = "fake_fb_uid", displayName = "Facebook User")
        _currentUser.value = user
        AppResult.Success(user)
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> = checkFailure {
        AppResult.Success(Unit)
    }

    override suspend fun updateDisplayName(name: String): AppResult<Unit> = checkFailure {
        _currentUser.value = _currentUser.value?.copy(displayName = name) ?: AuthUser(uid = "fake_uid", displayName = name)
        AppResult.Success(Unit)
    }

    override suspend fun signOut(): AppResult<Unit> = checkFailure {
        _currentUser.value = null
        AppResult.Success(Unit)
    }

    override suspend fun deleteAccount(): AppResult<Unit> = checkFailure {
        _currentUser.value = null
        AppResult.Success(Unit)
    }
}
