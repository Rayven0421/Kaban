package com.aetherbyte.kaban.data.cloud

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.AuthErrorReason
import com.aetherbyte.kaban.core.common.ConflictReason
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class FacebookSignInProvider @Inject constructor(
    private val availability: CloudAvailability,
) {

    private val callbackManager: CallbackManager = CallbackManager.Factory.create()

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        return callbackManager.onActivityResult(requestCode, resultCode, data)
    }

    suspend fun getAccessToken(activityContext: Context): AppResult<String> {
        if (!availability.isAvailable) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }

        val activity = activityContext as? Activity
            ?: return AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN))

        return try {
            suspendCancellableCoroutine { continuation ->
                val loginManager = LoginManager.getInstance()

                loginManager.registerCallback(
                    callbackManager,
                    object : FacebookCallback<LoginResult> {
                        override fun onSuccess(result: LoginResult) {
                            com.facebook.AccessToken.setCurrentAccessToken(result.accessToken)
                            val token = result.accessToken.token
                            if (continuation.isActive) {
                                continuation.resume(AppResult.Success(token))
                            }
                        }

                        override fun onCancel() {
                            if (continuation.isActive) {
                                continuation.resume(AppResult.Failure(AppError.Auth(AuthErrorReason.CANCELLED)))
                            }
                        }

                        override fun onError(error: FacebookException) {
                            Log.e("FacebookSignInProvider", "Facebook login failed", error)
                            if (continuation.isActive) {
                                continuation.resume(AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN)))
                            }
                        }
                    },
                )

                loginManager.logIn(activity, listOf("public_profile", "email"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("FacebookSignInProvider", "Get access token failed", e)
            AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN))
        }
    }

    fun signOut() {
        try {
            LoginManager.getInstance().logOut()
        } catch (e: Exception) {
            Log.e("FacebookSignInProvider", "Sign out failed", e)
        }
    }
}
