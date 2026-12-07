package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.model.Report
import java.io.OutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject

class XlsxReportWriter @Inject constructor() {

    fun write(report: Report, out: OutputStream) {
        val currency = SupportedCurrencies.byCode(report.currencyCode)
        val fractionDigits = currency.fractionDigits
        val moneyStyleIndex = if (fractionDigits == 0) 4 else 2

        val zip = ZipOutputStream(out)

        // 1. [Content_Types].xml
        zip.putNextEntry(ZipEntry("[Content_Types].xml"))
        zip.write(buildContentTypesXml().toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 2. _rels/.rels
        zip.putNextEntry(ZipEntry("_rels/.rels"))
        zip.write(buildRootRelsXml().toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 3. xl/workbook.xml
        zip.putNextEntry(ZipEntry("xl/workbook.xml"))
        zip.write(buildWorkbookXml().toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 4. xl/_rels/workbook.xml.rels
        zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
        zip.write(buildWorkbookRelsXml().toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 5. xl/styles.xml
        zip.putNextEntry(ZipEntry("xl/styles.xml"))
        zip.write(buildStylesXml().toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 6. xl/worksheets/sheet1.xml (Summary)
        zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
        zip.write(buildSummarySheetXml(report, fractionDigits, moneyStyleIndex).toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 7. xl/worksheets/sheet2.xml (By category)
        zip.putNextEntry(ZipEntry("xl/worksheets/sheet2.xml"))
        zip.write(buildCategorySheetXml(report, fractionDigits, moneyStyleIndex).toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        // 8. xl/worksheets/sheet3.xml (Transactions)
        zip.putNextEntry(ZipEntry("xl/worksheets/sheet3.xml"))
        zip.write(buildTransactionsSheetXml(report, fractionDigits, moneyStyleIndex).toByteArray(Charsets.UTF_8))
        zip.closeEntry()

        zip.flush()
    }

    private fun buildContentTypesXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
          <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
          <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
          <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
          <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
        </Types>
    """.trimIndent()

    private fun buildRootRelsXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
        </Relationships>
    """.trimIndent()

    private fun buildWorkbookXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
          <sheets>
            <sheet name="${ReportLabels.SHEET_SUMMARY}" sheetId="1" r:id="rId1"/>
            <sheet name="${ReportLabels.SHEET_BY_CATEGORY}" sheetId="2" r:id="rId2"/>
            <sheet name="${ReportLabels.SHEET_TRANSACTIONS}" sheetId="3" r:id="rId3"/>
          </sheets>
        </workbook>
    """.trimIndent()

    private fun buildWorkbookRelsXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
          <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
          <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
          <Relationship Id="rId4" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
        </Relationships>
    """.trimIndent()

    private fun buildStylesXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <numFmts count="2">
            <numFmt numFmtId="164" formatCode="#,##0.00"/>
            <numFmt numFmtId="165" formatCode="yyyy-mm-dd"/>
          </numFmts>
          <fonts count="2">
            <font><sz val="11"/><name val="Calibri"/></font>
            <font><b/><sz val="11"/><name val="Calibri"/></font>
          </fonts>
          <fills count="2">
            <fill><patternFill patternType="none"/></fill>
            <fill><patternFill patternType="gray125"/></fill>
          </fills>
          <borders count="1">
            <border><left/><right/><top/><bottom/><diagonal/></border>
          </borders>
          <cellStyleXfs count="1">
            <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
          </cellStyleXfs>
          <cellXfs count="6">
            <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
            <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0"/>
            <xf numFmtId="164" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
            <xf numFmtId="165" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
            <xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
            <xf numFmtId="10" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
          </cellXfs>
        </styleSheet>
    """.trimIndent()

    private fun buildSummarySheetXml(report: Report, fractionDigits: Int, moneyStyle: Int): String {
        val netSavingsMinor = report.totals.netSavingsMinor
        val netCashFlowMinor = report.totals.incomeMinor - report.totals.expenseMinor

        val rowsXml = StringBuilder()
        rowsXml.append(buildTextCellRow(1, "A", ReportLabels.PDF_TITLE, style = 1))
        rowsXml.append(buildDateCellRow(2, "A", "B", ReportLabels.SUMMARY_PERIOD_START, report.range.start))
        rowsXml.append(buildDateCellRow(3, "A", "B", ReportLabels.SUMMARY_PERIOD_END, report.range.end))
        rowsXml.append(buildTextCellRow(4, "A", "B", ReportLabels.SUMMARY_CURRENCY, report.currencyCode))
        rowsXml.append(buildDateCellRow(5, "A", "B", ReportLabels.SUMMARY_GENERATED_ON, report.generatedOn))
        rowsXml.append(buildMoneyCellRow(6, "A", "B", ReportLabels.SUMMARY_INCOME, report.totals.incomeMinor, fractionDigits, moneyStyle))
        rowsXml.append(buildMoneyCellRow(7, "A", "B", ReportLabels.SUMMARY_EXPENSE, report.totals.expenseMinor, fractionDigits, moneyStyle))
        rowsXml.append(buildMoneyCellRow(8, "A", "B", ReportLabels.SUMMARY_NET_SAVINGS, netSavingsMinor, fractionDigits, moneyStyle))
        rowsXml.append(buildMoneyCellRow(9, "A", "B", ReportLabels.SUMMARY_NET_CASH_FLOW, netCashFlowMinor, fractionDigits, moneyStyle))
        rowsXml.append(buildNumberCellRow(10, "A", "B", ReportLabels.SUMMARY_TRANSACTIONS, report.rows.size.toLong(), style = 4))

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <cols>
                <col min="1" max="1" width="20" customWidth="1"/>
                <col min="2" max="2" width="20" customWidth="1"/>
              </cols>
              <sheetData>
                $rowsXml
              </sheetData>
            </worksheet>
        """.trimIndent()
    }

    private fun buildCategorySheetXml(report: Report, fractionDigits: Int, moneyStyle: Int): String {
        val totalExpense = report.totals.expenseMinor
        val rowsXml = StringBuilder()

        // Header
        rowsXml.append("<row r=\"1\">")
        rowsXml.append(inlineStrCell("A1", ReportLabels.CATEGORY_HEADER_CATEGORY, style = 1))
        rowsXml.append(inlineStrCell("B1", ReportLabels.CATEGORY_HEADER_AMOUNT, style = 1))
        rowsXml.append(inlineStrCell("C1", ReportLabels.CATEGORY_HEADER_SHARE, style = 1))
        rowsXml.append("</row>")

        for ((index, cat) in report.categoryBreakdown.withIndex()) {
            val rowIndex = index + 2
            val shareFraction = if (totalExpense > 0) cat.amountMinor.toDouble() / totalExpense.toDouble() else 0.0
            val amountStr = toDecimalString(cat.amountMinor, fractionDigits)

            rowsXml.append("<row r=\"$rowIndex\">")
            rowsXml.append(inlineStrCell("A$rowIndex", cat.name))
            rowsXml.append("<c r=\"B$rowIndex\" s=\"$moneyStyle\"><v>$amountStr</v></c>")
            rowsXml.append("<c r=\"C$rowIndex\" s=\"5\"><v>$shareFraction</v></c>")
            rowsXml.append("</row>")
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <sheetViews>
                <sheetView tabSelected="1" workbookViewId="0">
                  <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
                </sheetView>
              </sheetViews>
              <cols>
                <col min="1" max="1" width="25" customWidth="1"/>
                <col min="2" max="2" width="15" customWidth="1"/>
                <col min="3" max="3" width="18" customWidth="1"/>
              </cols>
              <sheetData>
                $rowsXml
              </sheetData>
            </worksheet>
        """.trimIndent()
    }

    private fun buildTransactionsSheetXml(report: Report, fractionDigits: Int, moneyStyle: Int): String {
        val rowsXml = StringBuilder()

        // Header
        rowsXml.append("<row r=\"1\">")
        val headers = ReportLabels.CSV_HEADERS
        val cols = listOf("A", "B", "C", "D", "E", "F", "G")
        for (i in headers.indices) {
            rowsXml.append(inlineStrCell("${cols[i]}1", headers[i], style = 1))
        }
        rowsXml.append("</row>")

        for ((index, item) in report.rows.withIndex()) {
            val rowIndex = index + 2
            val tx = item.transaction
            val dateSerial = dateToSerial(tx.occurredOn)
            val typeStr = ReportLabels.typeLabel(tx.type)
            val catStr = item.categoryName ?: ""
            val goalStr = item.goalName ?: ""
            val descStr = tx.description
            val noteStr = tx.note ?: ""
            val amountStr = toDecimalString(tx.amountMinor, fractionDigits)

            rowsXml.append("<row r=\"$rowIndex\">")
            rowsXml.append("<c r=\"A$rowIndex\" s=\"3\"><v>$dateSerial</v></c>")
            rowsXml.append(inlineStrCell("B$rowIndex", typeStr))
            rowsXml.append(inlineStrCell("C$rowIndex", catStr))
            rowsXml.append(inlineStrCell("D$rowIndex", goalStr))
            rowsXml.append(inlineStrCell("E$rowIndex", descStr))
            rowsXml.append(inlineStrCell("F$rowIndex", noteStr))
            rowsXml.append("<c r=\"G$rowIndex\" s=\"$moneyStyle\"><v>$amountStr</v></c>")
            rowsXml.append("</row>")
        }

        return """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
              <sheetViews>
                <sheetView tabSelected="1" workbookViewId="0">
                  <pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/>
                </sheetView>
              </sheetViews>
              <cols>
                <col min="1" max="1" width="12" customWidth="1"/>
                <col min="2" max="2" width="18" customWidth="1"/>
                <col min="3" max="3" width="20" customWidth="1"/>
                <col min="4" max="4" width="20" customWidth="1"/>
                <col min="5" max="5" width="30" customWidth="1"/>
                <col min="6" max="6" width="30" customWidth="1"/>
                <col min="7" max="7" width="15" customWidth="1"/>
              </cols>
              <sheetData>
                $rowsXml
              </sheetData>
            </worksheet>
        """.trimIndent()
    }

    private fun inlineStrCell(ref: String, text: String, style: Int = 0): String {
        val escaped = escapeXml(text)
        val sAttr = if (style != 0) " s=\"$style\"" else ""
        return "<c r=\"$ref\" t=\"inlineStr\"$sAttr><is><t xml:space=\"preserve\">$escaped</t></is></c>"
    }

    private fun buildTextCellRow(rowIndex: Int, colA: String, label: String, style: Int = 1): String {
        return "<row r=\"$rowIndex\">${inlineStrCell("$colA$rowIndex", label, style)}</row>"
    }

    private fun buildTextCellRow(rowIndex: Int, colA: String, colB: String, label: String, value: String): String {
        return "<row r=\"$rowIndex\">${inlineStrCell("$colA$rowIndex", label, style = 1)}${inlineStrCell("$colB$rowIndex", value)}</row>"
    }

    private fun buildDateCellRow(rowIndex: Int, colA: String, colB: String, label: String, date: LocalDate): String {
        val dateSerial = dateToSerial(date)
        return "<row r=\"$rowIndex\">${inlineStrCell("$colA$rowIndex", label, style = 1)}<c r=\"$colB$rowIndex\" s=\"3\"><v>$dateSerial</v></c></row>"
    }

    private fun buildMoneyCellRow(rowIndex: Int, colA: String, colB: String, label: String, amountMinor: Long, fractionDigits: Int, moneyStyle: Int): String {
        val amountStr = toDecimalString(amountMinor, fractionDigits)
        return "<row r=\"$rowIndex\">${inlineStrCell("$colA$rowIndex", label, style = 1)}<c r=\"$colB$rowIndex\" s=\"$moneyStyle\"><v>$amountStr</v></c></row>"
    }

    private fun buildNumberCellRow(rowIndex: Int, colA: String, colB: String, label: String, value: Long, style: Int = 4): String {
        return "<row r=\"$rowIndex\">${inlineStrCell("$colA$rowIndex", label, style = 1)}<c r=\"$colB$rowIndex\" s=\"$style\"><v>$value</v></c></row>"
    }

    private fun dateToSerial(date: LocalDate): Long {
        return date.toEpochDay() + 25569
    }

    private fun toDecimalString(amountMinor: Long, fractionDigits: Int): String {
        val decimal = BigDecimal.valueOf(amountMinor).movePointLeft(fractionDigits)
        return if (fractionDigits == 0) {
            decimal.toBigInteger().toString()
        } else {
            decimal.setScale(fractionDigits, RoundingMode.UNNECESSARY).toPlainString()
        }
    }

    private fun escapeXml(text: String?): String {
        if (text == null) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch.code < 0x20 && ch != '\t' && ch != '\n' && ch != '\r') continue
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
