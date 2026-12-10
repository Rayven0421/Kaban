package com.aetherbyte.kaban.data.cloud

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.AuthErrorReason
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.domain.model.AuthUser
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authProvider: Provider<FirebaseAuth>,
    private val availability: CloudAvailability,
    @param:ApplicationContext private val context: Context
) : AuthRepository {

    override val isAvailable: Boolean
        get() = availability.isAvailable

    override val currentUser: Flow<AuthUser?> = if (!availability.isAvailable) {
        flowOf(null)
    } else {
        callbackFlow {
            val auth = authProvider.get()
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val firebaseUser = firebaseAuth.currentUser
                val user = firebaseUser?.toAuthUser()
                trySend(user)
            }
            auth.addAuthStateListener(listener)
            awaitClose {
                auth.removeAuthStateListener(listener)
            }
        }.distinctUntilChanged()
    }

    private suspend fun <T> safeAuthCall(
        block: suspend (FirebaseAuth) -> T
    ): AppResult<T> {
        if (!availability.isAvailable) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }
        return try {
            val auth = authProvider.get()
            val result = withTimeout(30_000) {
                block(auth)
            }
            AppResult.Success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (_: TimeoutCancellationException) {
            AppResult.Failure(AppError.Auth(AuthErrorReason.NETWORK))
        } catch (e: Exception) {
            val reason = FirebaseAuthErrorMapper.map(
                exceptionName = e::class.java.simpleName,
                errorCode = (e as? FirebaseAuthException)?.errorCode
            )
            AppResult.Failure(AppError.Auth(reason))
        }
    }

    override suspend fun signInWithEmail(email: String, password: String): AppResult<AuthUser> {
        return safeAuthCall { auth ->
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = authResult.user ?: error("User is null after sign in")
            user.toAuthUser()
        }
    }

    override suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String
    ): AppResult<AuthUser> {
        return safeAuthCall { auth ->
            val trimmedName = name.trim()
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = authResult.user ?: error("User is null after registration")
            if (trimmedName.isNotEmpty()) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(trimmedName)
                    .build()
                user.updateProfile(profileUpdates).await()
                user.reload().await()
            }
            user.toAuthUser()
        }
    }

    override suspend fun signInWithGoogleToken(idToken: String): AppResult<AuthUser> {
        return safeAuthCall { auth ->
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user ?: error("User is null after Google sign in")
            user.toAuthUser()
        }
    }

    override suspend fun signInWithFacebookToken(accessToken: String): AppResult<AuthUser> {
        return safeAuthCall { auth ->
            val credential = FacebookAuthProvider.getCredential(accessToken)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user ?: error("User is null after Facebook sign in")
            user.toAuthUser()
        }
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        val result: AppResult<Unit> = safeAuthCall { auth ->
            auth.sendPasswordResetEmail(email.trim()).await()
            Unit
        }
        if (result is AppResult.Failure && result.error is AppError.Auth && result.error.reason == AuthErrorReason.USER_NOT_FOUND) {
            return AppResult.Success(Unit)
        }
        return result
    }

    override suspend fun updateDisplayName(name: String): AppResult<Unit> {
        return safeAuthCall { auth ->
            val user = auth.currentUser ?: error("No current user to update display name")
            val trimmedName = name.trim()
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(trimmedName)
                .build()
            user.updateProfile(profileUpdates).await()
            user.reload().await()
            Unit
        }
    }

    override suspend fun signOut(): AppResult<Unit> {
        if (!availability.isAvailable) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }
        return try {
            authProvider.get().signOut()
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("AuthRepositoryImpl", "Failed to clear credential state", e)
            }
            try {
                com.facebook.login.LoginManager.getInstance().logOut()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("AuthRepositoryImpl", "Failed to log out of Facebook", e)
            }
            AppResult.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val reason = FirebaseAuthErrorMapper.map(
                exceptionName = e::class.java.simpleName,
                errorCode = (e as? FirebaseAuthException)?.errorCode
            )
            AppResult.Failure(AppError.Auth(reason))
        }
    }

    override suspend fun deleteAccount(): AppResult<Unit> {
        return safeAuthCall { auth ->
            val user = auth.currentUser ?: error("No current user to delete")
            user.delete().await()
            Unit
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val providers = providerData.mapNotNull { it.providerId }
        val photo = photoUrl?.toString() ?: providerData.firstNotNullOfOrNull { it.photoUrl?.toString() }
        return AuthUser(
            uid = uid,
            displayName = displayName,
            email = email,
            photoUrl = photo,
            providerIds = providers
        )
    }
}
