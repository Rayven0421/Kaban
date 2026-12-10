package com.aetherbyte.kaban.feature.account

import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.fakes.FakeAuthRepository
import com.aetherbyte.kaban.fakes.FakeDataManagementRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeSyncRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepo = FakeAuthRepository()
    private val prefsRepo = FakePreferencesRepository()
    private val syncRepo = FakeSyncRepository()
    private val dataManagementRepo = FakeDataManagementRepository()
    private val snackbarController = SnackbarController()

    @Test
    fun testSignOutClickShowsDialog() = runTest {
        val viewModel = AccountViewModel(authRepo, prefsRepo, syncRepo, dataManagementRepo, snackbarController)
        viewModel.uiState.test {
            val initial = awaitItem()
            viewModel.onSignOutClick()
            val updated = awaitItem()
            assertTrue(updated.showSignOutDialog)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun testConfirmSignOutClearsUser() = runTest {
        val repo = FakeAuthRepository(initialUser = com.aetherbyte.kaban.domain.model.AuthUser(uid = "fake_uid", email = "test@example.com"))
        val viewModel = AccountViewModel(repo, prefsRepo, syncRepo, dataManagementRepo, snackbarController)
        viewModel.onConfirmSignOut(removeLocalData = false)
        mainDispatcherRule.testDispatcher.scheduler.advanceUntilIdle()
        assertNull(repo.currentUser.value)
    }

    @Test
    fun testDeleteAccountRequiresTypedText() = runTest {
        val viewModel = AccountViewModel(authRepo, prefsRepo, syncRepo, dataManagementRepo, snackbarController)
        viewModel.onDeleteAccountClick()
        viewModel.onDeleteAccountTypedTextChange("DELETE")
        assertEquals("DELETE", viewModel.uiState.value.deleteAccountTypedText)
    }
}
