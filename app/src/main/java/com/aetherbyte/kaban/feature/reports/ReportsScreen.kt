package com.aetherbyte.kaban.feature.reports

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.DateField
import com.aetherbyte.kaban.core.designsystem.components.ErrorState
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.domain.money.MoneyFormatter
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.model.ReportFormat
import com.aetherbyte.kaban.navigation.ContentContainer
import java.io.OutputStream
import java.time.LocalDate

@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
        if (uri == null) {
            viewModel.onExportFailed()
            return@rememberLauncherForActivityResult
        }
        try {
            val stream: OutputStream? = context.contentResolver.openOutputStream(uri)
            if (stream != null) {
                viewModel.onExport(ReportFormat.PDF, stream)
            } else {
                viewModel.onExportFailed()
            }
        } catch (_: Exception) {
            viewModel.onExportFailed()
        }
    }

    val xlsxLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri: Uri? ->
        if (uri == null) {
            viewModel.onExportFailed()
            return@rememberLauncherForActivityResult
        }
        try {
            val stream: OutputStream? = context.contentResolver.openOutputStream(uri)
            if (stream != null) {
                viewModel.onExport(ReportFormat.XLSX, stream)
            } else {
                viewModel.onExportFailed()
            }
        } catch (_: Exception) {
            viewModel.onExportFailed()
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri == null) {
            viewModel.onExportFailed()
            return@rememberLauncherForActivityResult
        }
        try {
            val stream: OutputStream? = context.contentResolver.openOutputStream(uri)
            if (stream != null) {
                viewModel.onExport(ReportFormat.CSV, stream)
            } else {
                viewModel.onExportFailed()
            }
        } catch (_: Exception) {
            viewModel.onExportFailed()
        }
    }

    val getSuggestedFileName: (String) -> String = { ext ->
        val range = (uiState.preview as? UiState.Content)?.data?.range
        val start = range?.start?.toString() ?: "report"
        val end = range?.end?.toString() ?: ""
        if (end.isNotEmpty()) "kaban-report_${start}_to_$end.$ext" else "kaban-report_$start.$ext"
    }

    ReportsContent(
        uiState = uiState,
        onBack = onBack,
        onPresetSelected = viewModel::onPresetSelected,
        onCustomDatesSelected = viewModel::onCustomDatesSelected,
        onExportPdf = { pdfLauncher.launch(getSuggestedFileName("pdf")) },
        onExportXlsx = { xlsxLauncher.launch(getSuggestedFileName("xlsx")) },
        onExportCsv = { csvLauncher.launch(getSuggestedFileName("csv")) },
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsContent(
    uiState: ReportsUiState,
    onBack: () -> Unit,
    onPresetSelected: (ReportPreset) -> Unit,
    onCustomDatesSelected: (LocalDate?, LocalDate?) -> Unit,
    onExportPdf: () -> Unit,
    onExportXlsx: () -> Unit,
    onExportCsv: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.reports_title),
            onBack = onBack
        )

        ContentContainer(layout = layout) {
            val scrollState = rememberScrollState()

            if (layout.widthClass == LayoutWidth.COMPACT) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RangeControlsSection(
                        uiState = uiState,
                        onPresetSelected = onPresetSelected,
                        onCustomDatesSelected = onCustomDatesSelected
                    )

                    PreviewCard(
                        preview = uiState.preview,
                        canExport = uiState.canExport,
                        onRetry = onRetry
                    )

                    ExportButtonsSection(
                        isExporting = uiState.isExporting,
                        canExport = uiState.canExport,
                        onExportPdf = onExportPdf,
                        onExportXlsx = onExportXlsx,
                        onExportCsv = onExportCsv
                    )
                }
            } else {
                // Two-column layout for Medium and Expanded
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RangeControlsSection(
                            uiState = uiState,
                            onPresetSelected = onPresetSelected,
                            onCustomDatesSelected = onCustomDatesSelected
                        )

                        ExportButtonsSection(
                            isExporting = uiState.isExporting,
                            canExport = uiState.canExport,
                            onExportPdf = onExportPdf,
                            onExportXlsx = onExportXlsx,
                            onExportCsv = onExportCsv
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PreviewCard(
                            preview = uiState.preview,
                            canExport = uiState.canExport,
                            onRetry = onRetry
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun RangeControlsSection(
    uiState: ReportsUiState,
    onPresetSelected: (ReportPreset) -> Unit,
    onCustomDatesSelected: (LocalDate?, LocalDate?) -> Unit
) {
    KabanCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.reports_select_range),
                style = MaterialTheme.typography.titleMedium
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.preset == ReportPreset.THIS_MONTH,
                    onClick = { onPresetSelected(ReportPreset.THIS_MONTH) },
                    label = { Text(stringResource(R.string.reports_preset_this_month)) }
                )
                FilterChip(
                    selected = uiState.preset == ReportPreset.LAST_MONTH,
                    onClick = { onPresetSelected(ReportPreset.LAST_MONTH) },
                    label = { Text(stringResource(R.string.reports_preset_last_month)) }
                )
                FilterChip(
                    selected = uiState.preset == ReportPreset.CUSTOM,
                    onClick = { onPresetSelected(ReportPreset.CUSTOM) },
                    label = { Text(stringResource(R.string.reports_preset_custom)) }
                )
            }

            if (uiState.preset == ReportPreset.CUSTOM) {
                val today = LocalDate.now()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DateField(
                        date = uiState.customStart ?: today,
                        onDateSelected = { start -> onCustomDatesSelected(start, uiState.customEnd) },
                        label = stringResource(R.string.reports_custom_start),
                        error = null,
                        maxDate = today,
                        modifier = Modifier.weight(1f)
                    )
                    DateField(
                        date = uiState.customEnd ?: today,
                        onDateSelected = { end -> onCustomDatesSelected(uiState.customStart, end) },
                        label = stringResource(R.string.reports_custom_end),
                        error = null,
                        maxDate = today,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.rangeError != null) {
                    val errorText = uiState.rangeError.toUiText().asString()
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewCard(
    preview: UiState<Report>,
    canExport: Boolean,
    onRetry: () -> Unit
) {
    KabanCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.reports_preview_title),
                style = MaterialTheme.typography.titleMedium
            )

            when (preview) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    ErrorState(
                        message = preview.message.asString(),
                        onRetry = onRetry
                    )
                }
                is UiState.Empty -> {
                    Text(
                        text = stringResource(R.string.reports_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is UiState.Content -> {
                    val report = preview.data
                    val currency = SupportedCurrencies.byCode(report.currencyCode)

                    if (!canExport || report.rows.isEmpty()) {
                        Text(
                            text = stringResource(R.string.reports_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val netCash = report.totals.incomeMinor - report.totals.expenseMinor

                        Text(
                            text = stringResource(R.string.reports_formatted_pair, stringResource(R.string.reports_preview_income), MoneyFormatter.format(report.totals.incomeMinor, currency)),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.reports_formatted_pair, stringResource(R.string.reports_preview_expense), MoneyFormatter.format(report.totals.expenseMinor, currency)),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.reports_formatted_pair, stringResource(R.string.reports_preview_net_savings), MoneyFormatter.format(report.totals.netSavingsMinor, currency)),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.reports_formatted_pair, stringResource(R.string.reports_preview_net_cash_flow), MoneyFormatter.format(netCash, currency)),
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.reports_formatted_pair, stringResource(R.string.reports_preview_transactions), report.rows.size.toString()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (report.categoryBreakdown.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.reports_preview_top_categories),
                                style = MaterialTheme.typography.titleSmall
                            )
                            for (cat in report.categoryBreakdown.take(5)) {
                                Text(
                                    text = stringResource(R.string.reports_bullet_pair, cat.name, MoneyFormatter.format(cat.amountMinor, currency)),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportButtonsSection(
    isExporting: Boolean,
    canExport: Boolean,
    onExportPdf: () -> Unit,
    onExportXlsx: () -> Unit,
    onExportCsv: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isExporting) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        }

        KabanPrimaryButton(
            text = stringResource(R.string.reports_export_pdf),
            onClick = onExportPdf,
            enabled = canExport && !isExporting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reports_export_pdf")
        )

        KabanSecondaryButton(
            text = stringResource(R.string.reports_export_xlsx),
            onClick = onExportXlsx,
            enabled = canExport && !isExporting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reports_export_xlsx")
        )

        KabanSecondaryButton(
            text = stringResource(R.string.reports_export_csv),
            onClick = onExportCsv,
            enabled = canExport && !isExporting,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reports_export_csv")
        )
    }
}
