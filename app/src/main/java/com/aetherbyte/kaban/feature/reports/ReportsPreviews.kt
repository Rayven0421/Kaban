package com.aetherbyte.kaban.feature.reports

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import java.time.LocalDate

private val previewSampleRows = listOf(
    TransactionItem(
        transaction = Transaction(
            id = "tx1",
            type = TransactionType.EXPENSE,
            amountMinor = 25050,
            occurredOn = LocalDate.of(2026, 11, 2),
            categoryId = "cat1",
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
)

@Preview(name = "Reports Screen - Compact", widthDp = 360, heightDp = 800)
@Composable
fun ReportsScreenCompactPreview() {
    KabanTheme {
        ReportsContent(
            uiState = ReportsUiState(
                preset = ReportPreset.THIS_MONTH,
                preview = UiState.Content(
                    Report(
                        range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
                        currencyCode = "PHP",
                        generatedOn = LocalDate.of(2026, 11, 20),
                        totals = TypeTotals(900000, 236050, 250000, 30000),
                        categoryBreakdown = listOf(
                            CategoryTotal("cat1", "Bills & Utilities", -1, "bill", 150000, 1),
                            CategoryTotal("cat2", "Food & Dining", -1, "food", 66050, 3)
                        ),
                        rows = previewSampleRows
                    )
                ),
                canExport = true
            ),
            onBack = {},
            onPresetSelected = {},
            onCustomDatesSelected = { _, _ -> },
            onExportPdf = {},
            onExportXlsx = {},
            onExportCsv = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Reports Screen - Medium", widthDp = 700, heightDp = 900)
@Composable
fun ReportsScreenMediumPreview() {
    KabanTheme {
        ReportsContent(
            uiState = ReportsUiState(
                preset = ReportPreset.THIS_MONTH,
                preview = UiState.Content(
                    Report(
                        range = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
                        currencyCode = "PHP",
                        generatedOn = LocalDate.of(2026, 11, 20),
                        totals = TypeTotals(900000, 236050, 250000, 30000),
                        categoryBreakdown = listOf(
                            CategoryTotal("cat1", "Bills & Utilities", -1, "bill", 150000, 1),
                            CategoryTotal("cat2", "Food & Dining", -1, "food", 66050, 3)
                        ),
                        rows = previewSampleRows
                    )
                ),
                canExport = true
            ),
            onBack = {},
            onPresetSelected = {},
            onCustomDatesSelected = { _, _ -> },
            onExportPdf = {},
            onExportXlsx = {},
            onExportCsv = {},
            onRetry = {}
        )
    }
}
