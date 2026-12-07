package com.aetherbyte.kaban.feature.onboarding

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class OnboardingViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val preferencesRepo = FakePreferencesRepository()
    private val transactionRepo = FakeTransactionRepository()
    private val clock = FixedClock(LocalDate.of(2026, 11, 20))

    @Test
    fun testGetStartedWithAmount() = runTest {
        val viewModel = OnboardingViewModel(preferencesRepo, transactionRepo, clock)
        viewModel.onAmountChange("5000")
        viewModel.onGetStarted()

        val prefs = preferencesRepo.preferences.first()
        assertTrue(prefs.onboardingCompleted)
        assertEquals("PHP", prefs.currencyCode)

        val txs = transactionRepo.itemsState.value
        assertEquals(1, txs.size)
        assertEquals(500000L, txs.first().transaction.amountMinor)
        assertEquals("cat_income_opening", txs.first().transaction.categoryId)
    }

    @Test
    fun testGetStartedBlankAmount() = runTest {
        val viewModel = OnboardingViewModel(preferencesRepo, transactionRepo, clock)
        viewModel.onCurrencyChange(SupportedCurrencies.byCode("USD"))
        viewModel.onAmountChange("   ")
        viewModel.onGetStarted()

        val prefs = preferencesRepo.preferences.first()
        assertTrue(prefs.onboardingCompleted)
        assertEquals("USD", prefs.currencyCode)
        assertTrue(transactionRepo.itemsState.value.isEmpty())
    }

    @Test
    fun testSkip() = runTest {
        val viewModel = OnboardingViewModel(preferencesRepo, transactionRepo, clock)
        viewModel.onCurrencyChange(SupportedCurrencies.byCode("EUR"))
        viewModel.onSkip()

        val prefs = preferencesRepo.preferences.first()
        assertTrue(prefs.onboardingCompleted)
        assertEquals("EUR", prefs.currencyCode)
        assertTrue(transactionRepo.itemsState.value.isEmpty())
    }

    @Test
    fun testAddFailsFlagNotSet() = runTest {
        transactionRepo.failNext = AppError.Storage

        val viewModel = OnboardingViewModel(preferencesRepo, transactionRepo, clock)
        viewModel.onAmountChange("1000")
        viewModel.onGetStarted()

        val prefs = preferencesRepo.preferences.first()
        assertFalse(prefs.onboardingCompleted)
        assertNotNull(viewModel.uiState.value.generalError)
    }

    @Test
    fun testInvalidAmountFormat() = runTest {
        val viewModel = OnboardingViewModel(preferencesRepo, transactionRepo, clock)
        viewModel.onAmountChange("1e5")
        viewModel.onGetStarted()

        val state = viewModel.uiState.value
        assertNotNull(state.issue)
        assertEquals(ValidationError.AMOUNT_INVALID_FORMAT, state.issue?.error)

        val prefs = preferencesRepo.preferences.first()
        assertFalse(prefs.onboardingCompleted)
    }
}
