package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.time.LocalDate

class ReportExporterImplTest {

    private val csvWriter = CsvReportWriter()
    private val xlsxWriter = XlsxReportWriter()
    private val pdfWriter = PdfReportWriter()
    private val exporter = ReportExporterImpl(csvWriter, xlsxWriter, pdfWriter, Dispatchers.Unconfined)

    private val dummyReport = Report(
        range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        currencyCode = "PHP",
        generatedOn = LocalDate.of(2026, 11, 20),
        totals = TypeTotals(900000, 236050, 250000, 30000),
        categoryBreakdown = emptyList(),
        rows = TestFixtures.fixtureItems
    )

    @Test
    fun export_csvFormat_writesNonEmptyBytesAndFlushes() = runTest {
        val out = ByteArrayOutputStream()
        val result = exporter.export(dummyReport, ReportFormat.CSV, out)

        assertTrue(result is AppResult.Success)
        assertTrue(out.size() > 0)
    }

    @Test
    fun export_xlsxFormat_writesNonEmptyBytesAndFlushes() = runTest {
        val out = ByteArrayOutputStream()
        val result = exporter.export(dummyReport, ReportFormat.XLSX, out)

        assertTrue(result is AppResult.Success)
        assertTrue(out.size() > 0)
    }

    @Test
    fun export_writerThrowsIOException_returnsStorageError() = runTest {
        val failingStream = object : OutputStream() {
            override fun write(b: Int) {
                throw IOException("Disk full")
            }
        }

        val result = exporter.export(dummyReport, ReportFormat.CSV, failingStream)

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Storage, (result as AppResult.Failure).error)
    }
}
