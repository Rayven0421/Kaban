package com.aetherbyte.kaban.domain.usecase

import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FakeTransactionRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.TestFixtures
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BuildReportUseCaseTest {

    private val sortedFixtureItems = TestFixtures.fixtureItems.sortedWith(
        compareByDescending<TransactionItem> { it.transaction.occurredOn }
            .thenByDescending { it.transaction.createdAt }
    )
    private val transactionRepository = FakeTransactionRepository(sortedFixtureItems)
    private val preferencesRepository = FakePreferencesRepository()
    private val clock = FixedClock(LocalDate.of(2026, 11, 20))

    private val useCase = BuildReportUseCase(
        transactionRepository = transactionRepository,
        preferencesRepository = preferencesRepository,
        clock = clock
    )

    @Test
    fun buildReport_novemberFixture_returnsCorrectReportData() = runTest {
        val novRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))

        val report = useCase(novRange)

        assertEquals(novRange, report.range)
        assertEquals("PHP", report.currencyCode)
        assertEquals(LocalDate.of(2026, 11, 20), report.generatedOn)

        // Totals check
        assertEquals(900000L, report.totals.incomeMinor)
        assertEquals(236050L, report.totals.expenseMinor)
        assertEquals(250000L, report.totals.depositMinor)
        assertEquals(30000L, report.totals.withdrawalMinor)
        assertEquals(220000L, report.totals.netSavingsMinor)

        // Rows check (11 rows in November, newest first)
        assertEquals(11, report.rows.size)
        assertEquals(LocalDate.of(2026, 11, 20), report.rows.first().transaction.occurredOn)
        assertEquals(LocalDate.of(2026, 11, 1), report.rows.last().transaction.occurredOn)

        // Categories check (Bills, Food & Dining, Transport)
        assertEquals(3, report.categoryBreakdown.size)
        assertEquals("Bills & Utilities", report.categoryBreakdown[0].name)
        assertEquals(150000L, report.categoryBreakdown[0].amountMinor)
        assertEquals("Food & Dining", report.categoryBreakdown[1].name)
        assertEquals(66050L, report.categoryBreakdown[1].amountMinor)
        assertEquals("Transport", report.categoryBreakdown[2].name)
        assertEquals(20000L, report.categoryBreakdown[2].amountMinor)
    }

    @Test
    fun buildReport_octoberRange_returnsOpeningBalanceRowAndZeroIncome() = runTest {
        val octRange = DateRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31))

        val report = useCase(octRange)

        assertEquals(octRange, report.range)
        assertEquals(0L, report.totals.incomeMinor)
        assertEquals(1, report.rows.size)
        assertEquals("Opening balance", report.rows.first().transaction.description)
    }
}
