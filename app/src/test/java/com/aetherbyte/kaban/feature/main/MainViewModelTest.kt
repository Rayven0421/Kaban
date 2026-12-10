package com.aetherbyte.kaban.feature.main

import app.cash.turbine.test
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.fakes.FakeAuthRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepo = FakeAuthRepository()

    @Test
    fun testInitialUiStateReadyFromRepository() = runTest {
        val repo = FakePreferencesRepository(
            UserPreferences(themeMode = ThemeMode.DARK, onboardingCompleted = true, welcomeSeen = true)
        )
        val viewModel = MainViewModel(repo, authRepo)

        viewModel.uiState.test {
            assertEquals(MainUiState.Loading, awaitItem())
            assertEquals(
                MainUiState.Ready(themeMode = ThemeMode.DARK, onboardingCompleted = true, welcomeSeen = true),
                awaitItem()
            )
        }
    }

    @Test
    fun testRepositoryFailureEmitsFallbackState() = runTest {
        val repo = FakePreferencesRepository()
        repo.failNext = true
        val viewModel = MainViewModel(repo, authRepo)

        viewModel.uiState.test {
            assertEquals(MainUiState.Loading, awaitItem())
            assertEquals(
                MainUiState.Ready(themeMode = ThemeMode.SYSTEM, onboardingCompleted = false, welcomeSeen = false),
                awaitItem()
            )
        }
    }
}
