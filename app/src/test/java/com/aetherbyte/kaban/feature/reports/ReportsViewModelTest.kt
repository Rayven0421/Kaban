package com.aetherbyte.kaban.feature.reports

import app.cash.turbine.test
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.domain.usecase.BuildReportUseCase
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeReportExporter
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val transactionRepository = FakeTransactionRepository(TestFixtures.fixtureItems)
    private val preferencesRepository = FakePreferencesRepository()
    private val clock = FixedClock(LocalDate.of(2026, 11, 20))
    private val snackbarController = SnackbarController()
    private val buildReportUseCase = BuildReportUseCase(transactionRepository, preferencesRepository, clock)
    private val reportExporter = FakeReportExporter()

    private fun createViewModel() = ReportsViewModel(
        buildReportUseCase = buildReportUseCase,
        reportExporter = reportExporter,
        clock = clock,
        snackbarController = snackbarController
    )

    @Test
    fun init_thisMonthPreset_loadsNovemberFixtureReport() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(ReportPreset.THIS_MONTH, state.preset)
        assertNull(state.rangeError)
        assertTrue(state.canExport)

        val preview = state.preview
        assertTrue(preview is UiState.Content)
        val report = (preview as UiState.Content).data
        assertEquals(900000L, report.totals.incomeMinor)
        assertEquals(236050L, report.totals.expenseMinor)
        assertEquals(11, report.rows.size)
    }

    @Test
    fun onExport_success_postsSavedSnackbar() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        snackbarController.messages.test {
            val out = ByteArrayOutputStream()
            viewModel.onExport(ReportFormat.CSV, out)
            advanceUntilIdle()

            val msg = awaitItem()
            assertEquals(UiText.Resource(R.string.reports_saved), msg.text)
        }
    }

    @Test
    fun onExport_exporterFailure_postsFailedSnackbar() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        reportExporter.failNext = AppError.Storage

        snackbarController.messages.test {
            val out = ByteArrayOutputStream()
            viewModel.onExport(ReportFormat.CSV, out)
            advanceUntilIdle()

            val msg = awaitItem()
            assertEquals(UiText.Resource(R.string.reports_failed), msg.text)
        }
    }

    @Test
    fun customPreset_invalidRanges_setsRangeErrorAndDisablesExport() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // 1. Missing dates -> PERIOD_REQUIRED
        viewModel.onPresetSelected(ReportPreset.CUSTOM)
        advanceUntilIdle()

        var state = viewModel.uiState.value
        assertEquals(ValidationError.PERIOD_REQUIRED, state.rangeError)
        assertFalse(state.canExport)

        // 2. Start > End -> PERIOD_INVALID
        viewModel.onCustomDatesSelected(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 10))
        advanceUntilIdle()

        state = viewModel.uiState.value
        assertEquals(ValidationError.PERIOD_INVALID, state.rangeError)
        assertFalse(state.canExport)

        // 3. End in future -> DATE_IN_FUTURE
        viewModel.onCustomDatesSelected(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 25))
        advanceUntilIdle()

        state = viewModel.uiState.value
        assertEquals(ValidationError.DATE_IN_FUTURE, state.rangeError)
        assertFalse(state.canExport)

        // 4. Valid custom range
        viewModel.onCustomDatesSelected(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 15))
        advanceUntilIdle()

        state = viewModel.uiState.value
        assertNull(state.rangeError)
        assertTrue(state.canExport)
    }

    @Test
    fun emptyRange_disablesExport() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Select a future month / empty period range
        viewModel.onPresetSelected(ReportPreset.CUSTOM)
        viewModel.onCustomDatesSelected(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.rangeError)
        assertFalse(state.canExport)
        assertTrue(state.preview is UiState.Content)
        assertEquals(0, (state.preview as UiState.Content).data.rows.size)
    }
}
