package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.IoDispatcher
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.domain.repository.ReportExporter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.OutputStream
import javax.inject.Inject

class ReportExporterImpl @Inject constructor(
    private val csvWriter: CsvReportWriter,
    private val xlsxWriter: XlsxReportWriter,
    private val pdfWriter: PdfReportWriter,
    @param:IoDispatcher private val dispatcher: CoroutineDispatcher
) : ReportExporter {

    override suspend fun export(report: Report, format: ReportFormat, out: OutputStream): AppResult<Unit> {
        return withContext(dispatcher) {
            safeCall {
                when (format) {
                    ReportFormat.CSV -> csvWriter.write(report, out)
                    ReportFormat.XLSX -> xlsxWriter.write(report, out)
                    ReportFormat.PDF -> pdfWriter.write(report, out)
                }
                out.flush()
            }
        }
    }
}
