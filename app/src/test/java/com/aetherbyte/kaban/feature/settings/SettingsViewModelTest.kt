package com.aetherbyte.kaban.feature.settings

import app.cash.turbine.test
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.fakes.FakeAuthRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepo = FakeAuthRepository()

    @Test
    fun testOnThemeSelectedUpdatesRepository() = runTest {
        val repo = FakePreferencesRepository()
        val snackbarController = SnackbarController()
        val viewModel = SettingsViewModel(repo, authRepo, snackbarController)

        viewModel.uiState.test {
            assertEquals(ThemeMode.SYSTEM, awaitItem().themeMode)

            viewModel.onThemeSelected(ThemeMode.DARK)
            assertEquals(ThemeMode.DARK, awaitItem().themeMode)
            assertEquals(ThemeMode.DARK, repo.preferences.first().themeMode)
        }
    }

    @Test
    fun testThemeSelectionFailurePostsSnackbar() = runTest {
        val repo = FakePreferencesRepository()
        val snackbarController = SnackbarController()
        val viewModel = SettingsViewModel(repo, authRepo, snackbarController)

        repo.failNext = true

        snackbarController.messages.test {
            viewModel.onThemeSelected(ThemeMode.LIGHT)
            val msg = awaitItem()
            assertEquals(com.aetherbyte.kaban.R.string.error_storage, (msg.text as com.aetherbyte.kaban.core.common.UiText.Resource).id)
        }
    }

    @Test
    fun testRenameUpdatesPreferences() = runTest {
        val repo = FakePreferencesRepository()
        val snackbarController = SnackbarController()
        val viewModel = SettingsViewModel(repo, authRepo, snackbarController)

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEditNameClick()
            awaitItem()
            viewModel.onEditNameChange("Alex Reyes")
            awaitItem()
            viewModel.onSaveName()
            awaitItem()
            assertEquals("Alex Reyes", repo.preferences.first().displayName)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
