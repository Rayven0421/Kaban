package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.core.common.AuthErrorReason

object FirebaseAuthErrorMapper {
    fun map(exceptionName: String?, errorCode: String?): AuthErrorReason {
        if (exceptionName == null) return AuthErrorReason.UNKNOWN
        return when (exceptionName) {
            "FirebaseAuthInvalidCredentialsException" -> {
                if (errorCode == "ERROR_INVALID_EMAIL") {
                    AuthErrorReason.INVALID_EMAIL
                } else {
                    AuthErrorReason.INVALID_CREDENTIALS
                }
            }
            "FirebaseAuthInvalidUserException" -> {
                when (errorCode) {
                    "ERROR_USER_DISABLED" -> AuthErrorReason.ACCOUNT_DISABLED
                    "ERROR_USER_NOT_FOUND" -> AuthErrorReason.USER_NOT_FOUND
                    else -> AuthErrorReason.USER_NOT_FOUND
                }
            }
            "FirebaseAuthUserCollisionException" -> {
                when (errorCode) {
                    "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> AuthErrorReason.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL
                    "ERROR_EMAIL_ALREADY_IN_USE" -> AuthErrorReason.EMAIL_IN_USE
                    else -> AuthErrorReason.EMAIL_IN_USE
                }
            }
            "FirebaseAuthWeakPasswordException" -> AuthErrorReason.WEAK_PASSWORD
            "FirebaseAuthRecentLoginRequiredException" -> AuthErrorReason.REQUIRES_RECENT_LOGIN
            "FirebaseNetworkException" -> AuthErrorReason.NETWORK
            "FirebaseTooManyRequestsException" -> AuthErrorReason.TOO_MANY_REQUESTS
            "GetCredentialCancellationException" -> AuthErrorReason.CANCELLED
            else -> AuthErrorReason.UNKNOWN
        }
    }
}
