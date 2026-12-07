package com.aetherbyte.kaban.feature.reports

import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.model.Report
import java.time.LocalDate

enum class ReportPreset {
    THIS_MONTH,
    LAST_MONTH,
    CUSTOM
}

data class ReportsUiState(
    val preset: ReportPreset = ReportPreset.THIS_MONTH,
    val customStart: LocalDate? = null,
    val customEnd: LocalDate? = null,
    val rangeError: ValidationError? = null,
    val preview: UiState<Report> = UiState.Loading,
    val isExporting: Boolean = false,
    val canExport: Boolean = false
)
