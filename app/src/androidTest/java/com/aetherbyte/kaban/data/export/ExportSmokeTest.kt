package com.aetherbyte.kaban.data.export

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.repository.CategoryRepositoryImpl
import com.aetherbyte.kaban.data.repository.TransactionRepositoryImpl
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.UserPreferences
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.usecase.BuildReportUseCase
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.zip.ZipInputStream

@RunWith(AndroidJUnit4::class)
class ExportSmokeTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val clock: Clock = Clock.fixed(
        LocalDate.of(2026, 11, 20).atStartOfDay(ZoneId.of("Asia/Manila")).toInstant(),
        ZoneId.of("Asia/Manila")
    )
    private lateinit var database: KabanDatabase
    private lateinit var transactionRepository: TransactionRepositoryImpl
    private val preferencesRepository = object : PreferencesRepository {
        override val preferences: Flow<UserPreferences> = flowOf(UserPreferences(currencyCode = "PHP"))
        override suspend fun setThemeMode(mode: ThemeMode): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun setCurrency(code: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun setOnboardingCompleted(completed: Boolean): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun setLastBackupAt(epochMs: Long): AppResult<Unit> = AppResult.Success(Unit)
    }
    private val csvWriter = CsvReportWriter()
    private val xlsxWriter = XlsxReportWriter()
    private val pdfWriter = PdfReportWriter()

    @Before
    fun setUp() {
        val callback = DatabaseCallback(context, clock)
        database = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        val categoryValidator = CategoryValidator()
        CategoryRepositoryImpl(database, database.categoryDao(), categoryValidator, clock)
        val transactionValidator = TransactionValidator()

        transactionRepository = TransactionRepositoryImpl(
            database = database,
            transactionDao = database.transactionDao(),
            categoryDao = database.categoryDao(),
            goalDao = database.savingsGoalDao(),
            preferencesRepository = preferencesRepository,
            validator = transactionValidator,
            clock = clock
        )

        // Populate database with November fixture
        runBlocking {
            // Seed goals
            database.savingsGoalDao().insert(
                SavingsGoalEntity(
                    id = "goal_laptop",
                    name = "Laptop",
                    targetAmountMinor = 4000000,
                    targetDate = LocalDate.of(2027, 6, 30),
                    description = null,
                    colorArgb = -1,
                    iconKey = "laptop",
                    isArchived = false,
                    createdAt = 1000,
                    updatedAt = 1000
                )
            )
            database.savingsGoalDao().insert(
                SavingsGoalEntity(
                    id = "goal_emergency",
                    name = "Emergency fund",
                    targetAmountMinor = 1000000,
                    targetDate = null,
                    description = null,
                    colorArgb = -1,
                    iconKey = "shield",
                    isArchived = false,
                    createdAt = 2000,
                    updatedAt = 2000
                )
            )

            // Insert transactions
            val fixtureInputs = listOf(
                TransactionInput(TransactionType.INCOME, 500000, LocalDate.of(2026, 10, 31), "cat_income_opening", null, "Opening balance"),
                TransactionInput(TransactionType.INCOME, 800000, LocalDate.of(2026, 11, 1), "cat_income_allowance", null, "Allowance"),
                TransactionInput(TransactionType.EXPENSE, 25050, LocalDate.of(2026, 11, 2), "cat_expense_food", null, "Grocery"),
                TransactionInput(TransactionType.EXPENSE, 12000, LocalDate.of(2026, 11, 3), "cat_expense_transport", null, "Bus"),
                TransactionInput(TransactionType.EXPENSE, 150000, LocalDate.of(2026, 11, 5), "cat_expense_bills", null, "Electricity"),
                TransactionInput(TransactionType.EXPENSE, 31025, LocalDate.of(2026, 11, 7), "cat_expense_food", null, "Dinner"),
                TransactionInput(TransactionType.SAVINGS_DEPOSIT, 200000, LocalDate.of(2026, 11, 10), null, "goal_laptop", "Laptop deposit"),
                TransactionInput(TransactionType.EXPENSE, 9975, LocalDate.of(2026, 11, 12), "cat_expense_food", null, "Food"),
                TransactionInput(TransactionType.SAVINGS_DEPOSIT, 50000, LocalDate.of(2026, 11, 15), null, "goal_emergency", "Emergency deposit"),
                TransactionInput(TransactionType.SAVINGS_WITHDRAWAL, 30000, LocalDate.of(2026, 11, 18), null, "goal_laptop", "Laptop withdrawal"),
                TransactionInput(TransactionType.INCOME, 100000, LocalDate.of(2026, 11, 19), "cat_income_allowance", null, "Allowance"),
                TransactionInput(TransactionType.EXPENSE, 8000, LocalDate.of(2026, 11, 20), "cat_expense_transport", null, "Lunch")
            )

            for (input in fixtureInputs) {
                transactionRepository.add(input)
            }
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportSmokeTest_buildsReportAndExportsAllThreeFormatsSuccessfully() = runBlocking {
        val buildReportUseCase = BuildReportUseCase(transactionRepository, preferencesRepository, clock)
        val novRange = DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
        val report = buildReportUseCase(novRange)

        assertEquals(11, report.rows.size)
        assertEquals(900000L, report.totals.incomeMinor)
        assertEquals(236050L, report.totals.expenseMinor)

        // 1. Export CSV
        val csvFile = File(context.cacheDir, "smoke_report.csv")
        FileOutputStream(csvFile).use { out ->
            csvWriter.write(report, out)
        }
        assertTrue("CSV file should exist and be non-empty", csvFile.length() > 0)
        val csvBytes = csvFile.readBytes()
        assertEquals(0xEF.toByte(), csvBytes[0])
        assertEquals(0xBB.toByte(), csvBytes[1])
        assertEquals(0xBF.toByte(), csvBytes[2])

        // 2. Export XLSX
        val xlsxFile = File(context.cacheDir, "smoke_report.xlsx")
        FileOutputStream(xlsxFile).use { out ->
            xlsxWriter.write(report, out)
        }
        assertTrue("XLSX file should exist and be non-empty", xlsxFile.length() > 0)
        val xlsxEntries = mutableListOf<String>()
        ZipInputStream(FileInputStream(xlsxFile)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                xlsxEntries.add(entry.name)
                entry = zis.nextEntry
            }
        }
        assertTrue(xlsxEntries.contains("xl/worksheets/sheet1.xml"))
        assertTrue(xlsxEntries.contains("xl/worksheets/sheet2.xml"))
        assertTrue(xlsxEntries.contains("xl/worksheets/sheet3.xml"))

        // 3. Export PDF
        val pdfFile = File(context.cacheDir, "smoke_report.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfWriter.write(report, out)
        }
        assertTrue("PDF file should exist and be non-empty", pdfFile.length() > 0)
        val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(pfd)
        assertTrue(pdfRenderer.pageCount >= 1)
        pdfRenderer.close()
        pfd.close()
    }
}
