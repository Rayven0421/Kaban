package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.model.Report
import java.io.OutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject

class CsvReportWriter @Inject constructor() {

    fun write(report: Report, out: OutputStream) {
        val currency = SupportedCurrencies.byCode(report.currencyCode)
        val fractionDigits = currency.fractionDigits

        // Write UTF-8 BOM
        out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))

        val writer = out.bufferedWriter(Charsets.UTF_8)

        // Write header row
        writer.write(ReportLabels.CSV_HEADERS.joinToString(",") { formatField(it) })
        writer.write("\r\n")

        // Write transaction rows
        for (row in report.rows) {
            val dateStr = row.transaction.occurredOn.toString()
            val typeStr = ReportLabels.typeLabel(row.transaction.type)
            val categoryStr = sanitizeTextField(row.categoryName)
            val goalStr = sanitizeTextField(row.goalName)
            val descStr = sanitizeTextField(row.transaction.description)
            val noteStr = sanitizeTextField(row.transaction.note)

            val amountDecimal = BigDecimal.valueOf(row.transaction.amountMinor).movePointLeft(fractionDigits)
            val amountStr = if (fractionDigits == 0) {
                amountDecimal.toBigInteger().toString()
            } else {
                amountDecimal.setScale(fractionDigits, RoundingMode.UNNECESSARY).toPlainString()
            }

            val line = listOf(
                formatField(dateStr),
                formatField(typeStr),
                formatField(categoryStr),
                formatField(goalStr),
                formatField(descStr),
                formatField(noteStr),
                formatField(amountStr)
            ).joinToString(",")

            writer.write(line)
            writer.write("\r\n")
        }

        writer.flush()
    }

    private fun sanitizeTextField(text: String?): String {
        if (text.isNullOrEmpty()) return ""
        val firstChar = text.first()
        return if (firstChar == '=' || firstChar == '+' || firstChar == '-' || firstChar == '@' || firstChar == '\t' || firstChar == '\r') {
            "'$text"
        } else {
            text
        }
    }

    private fun formatField(field: String): String {
        val needsQuoting = field.contains(',') || field.contains('"') || field.contains('\r') || field.contains('\n')
        return if (needsQuoting) {
            "\"" + field.replace("\"", "\"\"") + "\""
        } else {
            field
        }
    }
}
