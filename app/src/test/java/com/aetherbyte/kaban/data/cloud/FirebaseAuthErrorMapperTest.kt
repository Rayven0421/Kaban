package com.aetherbyte.kaban.data.cloud

import com.aetherbyte.kaban.core.common.AuthErrorReason
import org.junit.Assert.assertEquals
import org.junit.Test

class FirebaseAuthErrorMapperTest {

    @Test
    fun mapExceptionNamesAndCodes() {
        assertEquals(
            AuthErrorReason.INVALID_EMAIL,
            FirebaseAuthErrorMapper.map("FirebaseAuthInvalidCredentialsException", "ERROR_INVALID_EMAIL")
        )
        assertEquals(
            AuthErrorReason.INVALID_CREDENTIALS,
            FirebaseAuthErrorMapper.map("FirebaseAuthInvalidCredentialsException", null)
        )
        assertEquals(
            AuthErrorReason.USER_NOT_FOUND,
            FirebaseAuthErrorMapper.map("FirebaseAuthInvalidUserException", "ERROR_USER_NOT_FOUND")
        )
        assertEquals(
            AuthErrorReason.ACCOUNT_DISABLED,
            FirebaseAuthErrorMapper.map("FirebaseAuthInvalidUserException", "ERROR_USER_DISABLED")
        )
        assertEquals(
            AuthErrorReason.EMAIL_IN_USE,
            FirebaseAuthErrorMapper.map("FirebaseAuthUserCollisionException", "ERROR_EMAIL_ALREADY_IN_USE")
        )
        assertEquals(
            AuthErrorReason.ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL,
            FirebaseAuthErrorMapper.map("FirebaseAuthUserCollisionException", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL")
        )
        assertEquals(
            AuthErrorReason.WEAK_PASSWORD,
            FirebaseAuthErrorMapper.map("FirebaseAuthWeakPasswordException", null)
        )
        assertEquals(
            AuthErrorReason.REQUIRES_RECENT_LOGIN,
            FirebaseAuthErrorMapper.map("FirebaseAuthRecentLoginRequiredException", null)
        )
        assertEquals(
            AuthErrorReason.NETWORK,
            FirebaseAuthErrorMapper.map("FirebaseNetworkException", null)
        )
        assertEquals(
            AuthErrorReason.TOO_MANY_REQUESTS,
            FirebaseAuthErrorMapper.map("FirebaseTooManyRequestsException", null)
        )
        assertEquals(
            AuthErrorReason.CANCELLED,
            FirebaseAuthErrorMapper.map("GetCredentialCancellationException", null)
        )
        assertEquals(
            AuthErrorReason.UNKNOWN,
            FirebaseAuthErrorMapper.map("SomeRandomException", null)
        )
        assertEquals(
            AuthErrorReason.UNKNOWN,
            FirebaseAuthErrorMapper.map(null, null)
        )
    }
}
