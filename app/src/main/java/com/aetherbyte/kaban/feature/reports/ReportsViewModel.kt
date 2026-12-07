package com.aetherbyte.kaban.feature.reports

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.domain.calc.PeriodResolver
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.domain.repository.ReportExporter
import com.aetherbyte.kaban.domain.usecase.BuildReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val buildReportUseCase: BuildReportUseCase,
    private val reportExporter: ReportExporter,
    private val clock: Clock,
    private val snackbarController: SnackbarController
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        loadReportForCurrentPreset()
    }

    fun onPresetSelected(preset: ReportPreset) {
        if (_uiState.value.preset == preset) return
        _uiState.update { it.copy(preset = preset, rangeError = null) }
        loadReportForCurrentPreset()
    }

    fun onCustomDatesSelected(start: LocalDate?, end: LocalDate?) {
        _uiState.update { it.copy(customStart = start, customEnd = end) }
        loadReportForCurrentPreset()
    }

    fun retry() {
        loadReportForCurrentPreset()
    }

    fun onExport(format: ReportFormat, out: OutputStream) {
        val currentPreview = (_uiState.value.preview as? UiState.Content)?.data ?: run {
            onExportFailed()
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                val result = reportExporter.export(currentPreview, format, out)
                when (result) {
                    is AppResult.Success -> {
                        snackbarController.show(SnackbarMessage(UiText.Resource(R.string.reports_saved)))
                    }
                    is AppResult.Failure -> {
                        snackbarController.show(SnackbarMessage(UiText.Resource(R.string.reports_failed)))
                    }
                }
            } catch (e: Exception) {
                Log.e("Kaban", "Export failed", e)
                snackbarController.show(SnackbarMessage(UiText.Resource(R.string.reports_failed)))
            } finally {
                try {
                    out.close()
                } catch (e: Exception) {
                    Log.e("Kaban", "Failed to close export output stream", e)
                }
                _uiState.update { it.copy(isExporting = false) }
            }
        }
    }

    fun onExportFailed() {
        viewModelScope.launch {
            snackbarController.show(SnackbarMessage(UiText.Resource(R.string.reports_failed)))
        }
    }

    private fun loadReportForCurrentPreset() {
        val state = _uiState.value
        val today = LocalDate.now(clock)

        val range: DateRange? = when (state.preset) {
            ReportPreset.THIS_MONTH -> {
                _uiState.update { it.copy(rangeError = null) }
                PeriodResolver.monthRange(YearMonth.now(clock))
            }
            ReportPreset.LAST_MONTH -> {
                _uiState.update { it.copy(rangeError = null) }
                PeriodResolver.monthRange(YearMonth.now(clock).minusMonths(1))
            }
            ReportPreset.CUSTOM -> {
                val start = state.customStart
                val end = state.customEnd
                when {
                    start == null || end == null -> {
                        _uiState.update { it.copy(rangeError = ValidationError.PERIOD_REQUIRED, preview = UiState.Empty, canExport = false) }
                        null
                    }
                    start > end -> {
                        _uiState.update { it.copy(rangeError = ValidationError.PERIOD_INVALID, preview = UiState.Empty, canExport = false) }
                        null
                    }
                    end > today -> {
                        _uiState.update { it.copy(rangeError = ValidationError.DATE_IN_FUTURE, preview = UiState.Empty, canExport = false) }
                        null
                    }
                    else -> {
                        _uiState.update { it.copy(rangeError = null) }
                        DateRange(start, end)
                    }
                }
            }
        }

        if (range == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(preview = UiState.Loading) }
            try {
                val report = buildReportUseCase(range)
                val canExport = report.rows.isNotEmpty()
                _uiState.update {
                    it.copy(
                        preview = UiState.Content(report),
                        canExport = canExport
                    )
                }
            } catch (e: Exception) {
                Log.e("Kaban", "Failed to load report", e)
                _uiState.update {
                    it.copy(
                        preview = UiState.Error(AppError.Unknown.toUiText()),
                        canExport = false
                    )
                }
            }
        }
    }
}
