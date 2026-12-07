package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.ReportFormat
import java.io.OutputStream

interface ReportExporter {
    suspend fun export(report: Report, format: ReportFormat, out: OutputStream): AppResult<Unit>
}
