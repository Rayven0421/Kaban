package com.aetherbyte.kaban.data.export

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class PdfReportWriterTest {

    private val writer = PdfReportWriter()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun write_novemberFixture_generatesValidPdfWithPagesAndContent() {
        val novRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val sampleRow = TransactionItem(
            transaction = Transaction(
                id = "1",
                type = TransactionType.EXPENSE,
                amountMinor = 25050,
                occurredOn = LocalDate.of(2026, 11, 2),
                categoryId = "cat_food",
                goalId = null,
                description = "Grocery",
                note = null,
                createdAt = 1000,
                updatedAt = 1000
            ),
            categoryName = "Food & Dining",
            categoryColorArgb = -1,
            categoryIconKey = "food",
            goalName = null
        )

        val report = Report(
            range = novRange,
            currencyCode = "PHP",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(900000, 236050, 250000, 30000),
            categoryBreakdown = emptyList(),
            rows = listOf(sampleRow)
        )

        val file = File(context.cacheDir, "test_report.pdf")
        FileOutputStream(file).use { out ->
            writer.write(report, out)
        }

        assertTrue(file.length() > 0)

        // Open with PdfRenderer
        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)

        assertTrue(renderer.pageCount >= 1)

        val page = renderer.openPage(0)
        val bitmap = android.graphics.Bitmap.createBitmap(page.width, page.height, android.graphics.Bitmap.Config.ARGB_8888)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        renderer.close()
        pfd.close()

        // Verify page-1 bitmap is not all white
        var nonWhitePixels = 0
        for (x in 0 until bitmap.width step 10) {
            for (y in 0 until bitmap.height step 10) {
                if (bitmap.getPixel(x, y) != android.graphics.Color.WHITE) {
                    nonWhitePixels++
                }
            }
        }
        assertTrue("Page 1 bitmap should contain rendered text", nonWhitePixels > 0)
    }

    @Test
    fun write_200RowsReport_paginatesAcrossMultiplePages() {
        val range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val rows = (1..200).map { i ->
            TransactionItem(
                transaction = Transaction(
                    id = "tx_$i",
                    type = TransactionType.EXPENSE,
                    amountMinor = 1000L * i,
                    occurredOn = LocalDate.of(2026, 11, 15),
                    categoryId = "cat1",
                    goalId = null,
                    description = "Expense item number $i with a somewhat longer description string to check layout",
                    note = null,
                    createdAt = 1000L + i,
                    updatedAt = 1000L + i
                ),
                categoryName = "Food & Dining",
                categoryColorArgb = -1,
                categoryIconKey = "food",
                goalName = null
            )
        }

        val report = Report(
            range = range,
            currencyCode = "PHP",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(0, 20000000, 0, 0),
            categoryBreakdown = emptyList(),
            rows = rows
        )

        val file = File(context.cacheDir, "test_200_rows.pdf")
        FileOutputStream(file).use { out ->
            writer.write(report, out)
        }

        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)

        assertTrue("200 rows report should paginate across at least 2 pages", renderer.pageCount >= 2)

        renderer.close()
        pfd.close()
    }
}
