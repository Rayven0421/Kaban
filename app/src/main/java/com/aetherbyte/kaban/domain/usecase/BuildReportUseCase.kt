package com.aetherbyte.kaban.domain.usecase

import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.Report
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class BuildReportUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(range: DateRange): Report {
        val totals = transactionRepository.observePeriodTotals(range).first()
        val categoryBreakdown = transactionRepository.observeExpenseByCategory(range).first()
        val rows = transactionRepository.getInRange(range)
        val currencyCode = preferencesRepository.preferences.first().currencyCode
        val generatedOn = LocalDate.now(clock)
        return Report(
            range = range,
            currencyCode = currencyCode,
            generatedOn = generatedOn,
            totals = totals,
            categoryBreakdown = categoryBreakdown,
            rows = rows
        )
    }
}
