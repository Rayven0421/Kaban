package com.aetherbyte.kaban.feature.account

import androidx.lifecycle.SavedStateHandle
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.domain.validation.AuthValidator
import com.aetherbyte.kaban.fakes.FakeAuthRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EmailAuthViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val authRepo = FakeAuthRepository()
    private val prefsRepo = FakePreferencesRepository()
    private val syncRepo = com.aetherbyte.kaban.fakes.FakeSyncRepository()
    private val validator = AuthValidator()
    private val snackbarController = SnackbarController()

    @Test
    fun testSuccessfulSignIn() = runTest {
        val savedState = SavedStateHandle(mapOf("mode" to "sign_in"))
        val viewModel = EmailAuthViewModel(savedState, authRepo, prefsRepo, syncRepo, validator, snackbarController)

        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("password123")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        val prefs = prefsRepo.preferences.first()
        assertTrue(prefs.welcomeSeen)
    }

    @Test
    fun testSuccessfulSignInWithCloudDataSetsOnboardingCompleted() = runTest {
        syncRepo.inspectAccountResult = com.aetherbyte.kaban.domain.model.AccountInspection(
            cloudCurrency = "USD",
            cloudHasData = true,
            localHasData = false,
            lastSyncedUid = null
        )
        val savedState = SavedStateHandle(mapOf("mode" to "sign_in"))
        val viewModel = EmailAuthViewModel(savedState, authRepo, prefsRepo, syncRepo, validator, snackbarController)

        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("password123")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        val prefs = prefsRepo.preferences.first()
        assertTrue(prefs.welcomeSeen)
        assertTrue(prefs.onboardingCompleted)
        org.junit.Assert.assertEquals("USD", prefs.currencyCode)
    }

    @Test
    fun testValidationFailure() = runTest {
        val savedState = SavedStateHandle(mapOf("mode" to "sign_in"))
        val viewModel = EmailAuthViewModel(savedState, authRepo, prefsRepo, syncRepo, validator, snackbarController)

        viewModel.onEmailChange("invalid-email")
        viewModel.onPasswordChange("123")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assert(!state.isSuccess)
    }
}
