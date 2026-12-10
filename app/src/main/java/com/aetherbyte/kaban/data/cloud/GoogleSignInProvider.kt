package com.aetherbyte.kaban.data.cloud

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.AuthErrorReason
import com.aetherbyte.kaban.core.common.ConflictReason
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleSignInProvider @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val availability: CloudAvailability,
) {

    suspend fun getIdToken(activityContext: Context): AppResult<String> {
        if (!availability.isAvailable) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }

        val resId = appContext.resources.getIdentifier("default_web_client_id", "string", appContext.packageName)
        val serverClientId = if (resId != 0) {
            appContext.getString(resId)
        } else {
            "72257569239-169ncsag00t1sb1cevmorkumfkmvnk5m.apps.googleusercontent.com"
        }
        if (serverClientId.isBlank()) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CLOUD_UNAVAILABLE))
        }

        return try {
            val googleIdOption = GetSignInWithGoogleOption.Builder(serverClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = CredentialManager.create(activityContext).getCredential(activityContext, request)
            val credential = result.credential

            if ((credential is CustomCredential) && (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                if (idToken.isNotBlank()) {
                    AppResult.Success(idToken)
                } else {
                    AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN))
                }
            } else {
                AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            AppResult.Failure(AppError.Auth(AuthErrorReason.CANCELLED))
        } catch (e: Exception) {
            Log.e("GoogleSignInProvider", "Get credential failed", e)
            AppResult.Failure(AppError.Auth(AuthErrorReason.UNKNOWN))
        }
    }
}
