package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.fakes.TestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.time.LocalDate

class CsvReportWriterTest {

    private val writer = CsvReportWriter()

    @Test
    fun write_novemberFixture_producesValidCsvWithBOM() {
        val novRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val rows = TestFixtures.fixtureItems.filter { it.transaction.occurredOn >= novRange.start && it.transaction.occurredOn <= novRange.end }
            .sortedWith(compareByDescending<TransactionItem> { it.transaction.occurredOn }.thenByDescending { it.transaction.createdAt })

        val report = Report(
            range = novRange,
            currencyCode = "PHP",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(900000, 236050, 250000, 30000),
            categoryBreakdown = emptyList(),
            rows = rows
        )

        val out = ByteArrayOutputStream()
        writer.write(report, out)
        val bytes = out.toByteArray()

        // Check UTF-8 BOM
        assertEquals(0xEF.toByte(), bytes[0])
        assertEquals(0xBB.toByte(), bytes[1])
        assertEquals(0xBF.toByte(), bytes[2])

        // Parse content skipping BOM
        val csvString = String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        val lines = csvString.split("\r\n").filter { it.isNotEmpty() }

        // Header + 11 data rows = 12 lines
        assertEquals(12, lines.size)
        assertEquals("Date,Type,Category,Goal,Description,Note,Amount", lines[0])

        // Check amount formatting (e.g. 250.50)
        assertTrue(csvString.contains("250.50"))
    }

    @Test
    fun write_formulaInjectionAndQuoting_neutralizesAndQuotes() {
        val range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val tx1 = TransactionItem(
            transaction = Transaction(
                id = "1",
                type = TransactionType.EXPENSE,
                amountMinor = 10000,
                occurredOn = LocalDate.of(2026, 11, 1),
                categoryId = "cat1",
                goalId = null,
                description = "=1+1",
                note = "Note with \"quotes\" and , commas",
                createdAt = 1000,
                updatedAt = 1000
            ),
            categoryName = "Food & Dining",
            categoryColorArgb = -1,
            categoryIconKey = "food",
            goalName = null
        )

        val report = Report(
            range = range,
            currencyCode = "PHP",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(0, 10000, 0, 0),
            categoryBreakdown = emptyList(),
            rows = listOf(tx1)
        )

        val out = ByteArrayOutputStream()
        writer.write(report, out)
        val csvString = String(out.toByteArray(), 3, out.size() - 3, Charsets.UTF_8)

        // Formula injection neutralized with '
        assertTrue(csvString.contains("'=1+1"))
        // Quotes doubled and field quoted
        assertTrue(csvString.contains("\"Note with \"\"quotes\"\" and , commas\""))
    }

    @Test
    fun write_jpyCurrency_formatsNoDecimals() {
        val range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val tx1 = TransactionItem(
            transaction = Transaction(
                id = "1",
                type = TransactionType.EXPENSE,
                amountMinor = 1500,
                occurredOn = LocalDate.of(2026, 11, 1),
                categoryId = "cat1",
                goalId = null,
                description = "Ramen",
                note = null,
                createdAt = 1000,
                updatedAt = 1000
            ),
            categoryName = "Food",
            categoryColorArgb = -1,
            categoryIconKey = "food",
            goalName = null
        )

        val report = Report(
            range = range,
            currencyCode = "JPY",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(0, 1500, 0, 0),
            categoryBreakdown = emptyList(),
            rows = listOf(tx1)
        )

        val out = ByteArrayOutputStream()
        writer.write(report, out)
        val csvString = String(out.toByteArray(), 3, out.size() - 3, Charsets.UTF_8)

        assertTrue(csvString.contains(",1500"))
    }
}
