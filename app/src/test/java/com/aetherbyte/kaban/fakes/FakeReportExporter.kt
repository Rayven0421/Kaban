package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.domain.repository.ReportExporter
import java.io.OutputStream

class FakeReportExporter : ReportExporter {
    var lastExportedReport: Report? = null
        private set
    var lastExportedFormat: ReportFormat? = null
        private set
    var failNext: AppError? = null

    override suspend fun export(report: Report, format: ReportFormat, out: OutputStream): AppResult<Unit> {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        lastExportedReport = report
        lastExportedFormat = format
        out.write(1)
        return AppResult.Success(Unit)
    }
}
