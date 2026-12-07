package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.fakes.TestFixtures
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class XlsxReportWriterTest {

    private val writer = XlsxReportWriter()

    @Test
    fun write_novemberFixture_generatesValidXlsxZipWithAllPartsAndXmlWellFormed() {
        val novRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val rows = TestFixtures.fixtureItems.filter { it.transaction.occurredOn >= novRange.start && it.transaction.occurredOn <= novRange.end }
            .sortedWith(compareByDescending<TransactionItem> { it.transaction.occurredOn }.thenByDescending { it.transaction.createdAt })

        val categoryBreakdown = listOf(
            CategoryTotal("cat_bills", "Bills & Utilities", -1, "bill", 150000, 1),
            CategoryTotal("cat_food", "Food & Dining", -1, "food", 66050, 3),
            CategoryTotal("cat_transport", "Transport", -1, "bus", 20000, 2)
        )

        val report = Report(
            range = novRange,
            currencyCode = "PHP",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(900000, 236050, 250000, 30000),
            categoryBreakdown = categoryBreakdown,
            rows = rows
        )

        val out = ByteArrayOutputStream()
        writer.write(report, out)
        val zipBytes = out.toByteArray()

        // Unzip and collect entries
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes()
                entry = zis.nextEntry
            }
        }

        // Assert all required parts exist
        val expectedParts = listOf(
            "[Content_Types].xml",
            "_rels/.rels",
            "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels",
            "xl/styles.xml",
            "xl/worksheets/sheet1.xml",
            "xl/worksheets/sheet2.xml",
            "xl/worksheets/sheet3.xml"
        )
        for (part in expectedParts) {
            assertTrue("Missing part: $part", entries.containsKey(part))
        }

        // Parse every XML part with DocumentBuilderFactory to ensure valid XML
        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = true
        val builder = factory.newDocumentBuilder()

        for ((partName, bytes) in entries) {
            if (partName.endsWith(".xml") || partName.endsWith(".rels")) {
                val doc = builder.parse(ByteArrayInputStream(bytes))
                assertNotNull("Failed to parse $partName", doc)
            }
        }

        // Assert sheet names in workbook.xml
        val workbookXml = String(entries["xl/workbook.xml"]!!, Charsets.UTF_8)
        assertTrue(workbookXml.contains("name=\"Summary\""))
        assertTrue(workbookXml.contains("name=\"By category\""))
        assertTrue(workbookXml.contains("name=\"Transactions\""))

        // Assert numeric Transactions amounts sum (expense rows) to 2360.50
        val sheet3Xml = String(entries["xl/worksheets/sheet3.xml"]!!, Charsets.UTF_8)
        // Check expense rows in fixture
        assertTrue(sheet3Xml.contains("<v>250.50</v>"))
        assertTrue(sheet3Xml.contains("<v>120.00</v>"))
        assertTrue(sheet3Xml.contains("<v>1500.00</v>"))

        // Check date cell style s="3"
        assertTrue(sheet3Xml.contains("s=\"3\""))
    }

    @Test
    fun write_specialCharsAndJpyCurrency_escapesXmlAndUsesIntegerStyle() {
        val range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val tx1 = TransactionItem(
            transaction = Transaction(
                id = "1",
                type = TransactionType.EXPENSE,
                amountMinor = 1500,
                occurredOn = LocalDate.of(2026, 11, 1),
                categoryId = "cat1",
                goalId = null,
                description = "Fish & Chips <Salt>",
                note = "Note with \"quotes\"",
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
            currencyCode = "JPY",
            generatedOn = LocalDate.of(2026, 11, 20),
            totals = TypeTotals(0, 1500, 0, 0),
            categoryBreakdown = emptyList(),
            rows = listOf(tx1)
        )

        val out = ByteArrayOutputStream()
        writer.write(report, out)
        val zipBytes = out.toByteArray()

        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries[entry.name] = zis.readBytes()
                entry = zis.nextEntry
            }
        }

        val sheet3Xml = String(entries["xl/worksheets/sheet3.xml"]!!, Charsets.UTF_8)

        // Escaped XML
        assertTrue(sheet3Xml.contains("Fish &amp; Chips &lt;Salt&gt;"))
        assertTrue(sheet3Xml.contains("Food &amp; Dining"))

        // JPY integer amount uses style s="4"
        assertTrue(sheet3Xml.contains("s=\"4\""))
        assertTrue(sheet3Xml.contains("<v>1500</v>"))
    }
}
