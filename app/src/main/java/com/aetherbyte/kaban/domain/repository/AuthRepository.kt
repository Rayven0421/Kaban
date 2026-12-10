package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isAvailable: Boolean
    val currentUser: Flow<AuthUser?>
    suspend fun signInWithEmail(email: String, password: String): AppResult<AuthUser>
    suspend fun registerWithEmail(name: String, email: String, password: String): AppResult<AuthUser>
    suspend fun signInWithGoogleToken(idToken: String): AppResult<AuthUser>
    suspend fun signInWithFacebookToken(accessToken: String): AppResult<AuthUser>
    suspend fun sendPasswordReset(email: String): AppResult<Unit>
    suspend fun updateDisplayName(name: String): AppResult<Unit>
    suspend fun signOut(): AppResult<Unit>
    suspend fun deleteAccount(): AppResult<Unit>
}
