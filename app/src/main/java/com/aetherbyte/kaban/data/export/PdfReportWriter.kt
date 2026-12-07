package com.aetherbyte.kaban.data.export

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.TransactionItem
import java.io.OutputStream
import java.util.Locale
import javax.inject.Inject

class PdfReportWriter @Inject constructor() {

    companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN_LEFT = 40f
        const val MARGIN_RIGHT = 555f
        const val MARGIN_TOP = 40f
        const val MARGIN_BOTTOM = 800f
        const val ROW_HEIGHT = 16f

        // Table column X positions
        const val COL_DATE_X = 40f
        const val COL_TYPE_X = 112f
        const val COL_CAT_GOAL_X = 194f
        const val COL_DESC_X = 326f
        const val COL_AMOUNT_X = 555f // right-aligned
    }

    fun write(report: Report, out: OutputStream) {
        val currency = SupportedCurrencies.byCode(report.currencyCode)
        val pdfDoc = PdfDocument()

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subheaderPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
        }
        val textRightPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val headerRightPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
            isAntiAlias = true
        }

        // Calculate layout / pagination pass
        val pagesLayout = calculatePagesLayout(report)
        val totalPages = pagesLayout.size

        for ((pageIndex, pageItems) in pagesLayout.withIndex()) {
            val pageNumber = pageIndex + 1
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            var y = MARGIN_TOP

            if (pageNumber == 1) {
                // Header block
                canvas.drawText(ReportLabels.PDF_TITLE, MARGIN_LEFT, y, titlePaint)
                y += 24f

                val rangeText = "Period: ${report.range.start} to ${report.range.end}"
                canvas.drawText(rangeText, MARGIN_LEFT, y, textPaint)
                y += 14f

                val genText = "Generated: ${report.generatedOn} | Currency: ${report.currencyCode}"
                canvas.drawText(genText, MARGIN_LEFT, y, textPaint)
                y += 20f

                canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, linePaint)
                y += 16f

                // Summary section
                canvas.drawText("Summary", MARGIN_LEFT, y, headerPaint)
                y += 16f

                val incText = "Income: ${MoneyFormatter.format(report.totals.incomeMinor, currency)}"
                val expText = "Expense: ${MoneyFormatter.format(report.totals.expenseMinor, currency)}"
                canvas.drawText(incText, MARGIN_LEFT, y, textPaint)
                canvas.drawText(expText, MARGIN_LEFT + 200f, y, textPaint)
                y += 14f

                val netSavText = "Net savings: ${MoneyFormatter.format(report.totals.netSavingsMinor, currency)}"
                val netCashText = "Net cash flow: ${MoneyFormatter.format(report.totals.incomeMinor - report.totals.expenseMinor, currency)}"
                canvas.drawText(netSavText, MARGIN_LEFT, y, textPaint)
                canvas.drawText(netCashText, MARGIN_LEFT + 200f, y, textPaint)
                y += 20f

                // Category breakdown section if present
                if (report.categoryBreakdown.isNotEmpty()) {
                    canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, linePaint)
                    y += 16f
                    canvas.drawText("Category Breakdown", MARGIN_LEFT, y, headerPaint)
                    y += 16f

                    val totalExp = report.totals.expenseMinor
                    for (cat in report.categoryBreakdown) {
                        val sharePercent = if (totalExp > 0) (cat.amountMinor.toDouble() * 100 / totalExp.toDouble()) else 0.0
                        val catLine = "${cat.name}: ${MoneyFormatter.format(cat.amountMinor, currency)} (${String.format(Locale.US, "%.1f", sharePercent)}%)"
                        canvas.drawText(truncateText(catLine, 500f, textPaint), MARGIN_LEFT, y, textPaint)
                        y += 14f
                    }
                    y += 10f
                }

                canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, linePaint)
                y += 16f
            }

            // Transactions Table Header
            if (report.rows.isEmpty()) {
                canvas.drawText("No transactions in this period", MARGIN_LEFT, y, textPaint)
            } else {
                canvas.drawText("Transactions", MARGIN_LEFT, y, headerPaint)
                y += 16f

                canvas.drawText(ReportLabels.PDF_HEADERS[0], COL_DATE_X, y, subheaderPaint)
                canvas.drawText(ReportLabels.PDF_HEADERS[1], COL_TYPE_X, y, subheaderPaint)
                canvas.drawText(ReportLabels.PDF_HEADERS[2], COL_CAT_GOAL_X, y, subheaderPaint)
                canvas.drawText(ReportLabels.PDF_HEADERS[3], COL_DESC_X, y, subheaderPaint)
                canvas.drawText(ReportLabels.PDF_HEADERS[4], COL_AMOUNT_X, y, headerRightPaint)
                y += 8f
                canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, linePaint)
                y += 14f

                // Draw page items
                for (item in pageItems) {
                    val tx = item.transaction
                    val catOrGoal = item.categoryName ?: item.goalName ?: ""
                    val amountFormatted = MoneyFormatter.format(tx.amountMinor, currency)

                    val dateText = truncateText(tx.occurredOn.toString(), COL_TYPE_X - COL_DATE_X - 4f, textPaint)
                    val typeText = truncateText(ReportLabels.typeLabel(tx.type), COL_CAT_GOAL_X - COL_TYPE_X - 4f, textPaint)
                    val catGoalText = truncateText(catOrGoal, COL_DESC_X - COL_CAT_GOAL_X - 4f, textPaint)
                    val descText = truncateText(tx.description, COL_AMOUNT_X - COL_DESC_X - 80f, textPaint)

                    canvas.drawText(dateText, COL_DATE_X, y, textPaint)
                    canvas.drawText(typeText, COL_TYPE_X, y, textPaint)
                    canvas.drawText(catGoalText, COL_CAT_GOAL_X, y, textPaint)
                    canvas.drawText(descText, COL_DESC_X, y, textPaint)
                    canvas.drawText(amountFormatted, COL_AMOUNT_X, y, textRightPaint)

                    y += ROW_HEIGHT
                }
            }

            // Footer
            val footerText = "Page $pageNumber of $totalPages"
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(footerText, PAGE_WIDTH / 2f, MARGIN_BOTTOM + 20f, textPaint)
            textPaint.textAlign = Paint.Align.LEFT

            pdfDoc.finishPage(page)
        }

        pdfDoc.writeTo(out)
        pdfDoc.close()
    }

    private fun calculatePagesLayout(report: Report): List<List<TransactionItem>> {
        if (report.rows.isEmpty()) {
            return listOf(emptyList())
        }

        val pages = mutableListOf<List<TransactionItem>>()
        var currentOffset = 0
        val totalRows = report.rows.size

        // Page 1 header height calculation
        var page1TopY = MARGIN_TOP + 24f + 14f + 20f + 16f + 16f + 16f + 14f + 20f + 16f
        if (report.categoryBreakdown.isNotEmpty()) {
            page1TopY += 16f + 16f + (report.categoryBreakdown.size * 14f) + 10f + 16f
        }
        page1TopY += 16f + 16f + 8f + 14f // Transactions title + headers

        val page1AvailableSpace = MARGIN_BOTTOM - page1TopY
        val page1Capacity = (page1AvailableSpace / ROW_HEIGHT).toInt().coerceAtLeast(1)

        val page1Count = minOf(page1Capacity, totalRows)
        pages.add(report.rows.subList(0, page1Count))
        currentOffset += page1Count

        // Subsequent pages layout
        val otherPageTopY = MARGIN_TOP + 16f + 16f + 8f + 14f
        val otherPageAvailableSpace = MARGIN_BOTTOM - otherPageTopY
        val otherPageCapacity = (otherPageAvailableSpace / ROW_HEIGHT).toInt().coerceAtLeast(1)

        while (currentOffset < totalRows) {
            val count = minOf(otherPageCapacity, totalRows - currentOffset)
            pages.add(report.rows.subList(currentOffset, currentOffset + count))
            currentOffset += count
        }

        return pages
    }

    private fun truncateText(text: String, maxWidth: Float, paint: Paint): String {
        if (maxWidth <= 0) return ""
        val count = paint.breakText(text, true, maxWidth, null)
        if (count >= text.length) {
            return text
        }
        val ellipsis = "…"
        val ellipsisWidth = paint.measureText(ellipsis)
        val availableWidth = maxWidth - ellipsisWidth
        if (availableWidth <= 0) return ellipsis
        val truncatedCount = paint.breakText(text, true, availableWidth, null)
        return text.substring(0, truncatedCount) + ellipsis
    }
}
