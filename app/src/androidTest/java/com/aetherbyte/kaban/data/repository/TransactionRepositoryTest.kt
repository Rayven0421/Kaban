package com.aetherbyte.kaban.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.local.DatabaseCallback
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.preferences.PreferencesDataSource
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.Clock
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TransactionRepositoryTest {

    private lateinit var db: KabanDatabase
    private lateinit var repository: TransactionRepositoryImpl
    private val clock = Clock.systemDefaultZone()
    private lateinit var prefsFile: File

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val callback = DatabaseCallback(context, clock)
        db = Room.inMemoryDatabaseBuilder(context, KabanDatabase::class.java)
            .addCallback(callback)
            .allowMainThreadQueries()
            .build()

        db.openHelper.writableDatabase

        // Insert a goal for savings tests
        val goalDao = db.savingsGoalDao()
        val now = clock.millis()
        goalDao.insert(
            SavingsGoalEntity(
                id = "goal_test",
                name = "Test Goal",
                targetAmountMinor = 1000000,
                targetDate = LocalDate.now().plusMonths(1),
                description = null,
                colorArgb = 0,
                iconKey = "savings",
                isArchived = false,
                createdAt = now,
                updatedAt = now
            )
        )

        prefsFile = File(context.cacheDir, "test_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = { prefsFile }
        )
        val preferencesRepo = PreferencesRepositoryImpl(PreferencesDataSource(dataStore))

        repository = TransactionRepositoryImpl(
            database = db,
            transactionDao = db.transactionDao(),
            categoryDao = db.categoryDao(),
            goalDao = db.savingsGoalDao(),
            preferencesRepository = preferencesRepo,
            validator = TransactionValidator(),
            clock = clock
        )
    }

    @After
    fun tearDown() {
        db.close()
        if (prefsFile.exists()) {
            prefsFile.delete()
        }
    }

    @Test
    fun addValidExpense_success() = runBlocking {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 100050,
            date = LocalDate.now(),
            categoryId = "cat_expense_food",
            goalId = null,
            description = "Lunch",
            note = null
        )
        val result = repository.add(input)
        assertTrue(result is AppResult.Success)
        val tx = (result as AppResult.Success).value
        assertEquals(100050L, tx.amountMinor)
        assertEquals("Lunch", tx.description)
    }

    @Test
    fun addInvalidTransaction_validationFailure() = runBlocking {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = -100,
            date = LocalDate.now(),
            categoryId = "cat_expense_food",
            goalId = null,
            description = "",
            note = null
        )
        val result = repository.add(input)
        assertTrue(result is AppResult.Failure)
        assertTrue((result as AppResult.Failure).error is AppError.Validation)
    }

    @Test
    fun savingsAtomicity_withdrawalExceedingSaved_rejected() = runBlocking {
        val withdrawal = TransactionInput(
            type = TransactionType.SAVINGS_WITHDRAWAL,
            amountMinor = 50000,
            date = LocalDate.now(),
            categoryId = null,
            goalId = "goal_test",
            description = "Withdraw",
            note = null
        )
        val result = repository.add(withdrawal)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED)), result)

        val recent = repository.observeRecent(10).first()
        assertTrue(recent.isEmpty())
    }

    @Test
    fun savingsAtomicity_deleteDepositWithWithdrawal_rejected() = runBlocking {
        val deposit = TransactionInput(
            type = TransactionType.SAVINGS_DEPOSIT,
            amountMinor = 100000,
            date = LocalDate.now(),
            categoryId = null,
            goalId = "goal_test",
            description = "Deposit",
            note = null
        )
        val addDeposit = repository.add(deposit)
        assertTrue(addDeposit is AppResult.Success)
        val depositTx = (addDeposit as AppResult.Success).value

        val withdrawal = TransactionInput(
            type = TransactionType.SAVINGS_WITHDRAWAL,
            amountMinor = 50000,
            date = LocalDate.now(),
            categoryId = null,
            goalId = "goal_test",
            description = "Withdraw",
            note = null
        )
        val addWithdrawal = repository.add(withdrawal)
        assertTrue(addWithdrawal is AppResult.Success)

        val deleteResult = repository.delete(depositTx.id)
        assertEquals(AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED)), deleteResult)

        val fetched = repository.getById(depositTx.id)
        assertTrue(fetched != null)
    }

    @Test
    fun addUpdateDeleteRestore_roundTrip() = runBlocking {
        val input = TransactionInput(
            type = TransactionType.EXPENSE,
            amountMinor = 20000,
            date = LocalDate.now(),
            categoryId = "cat_expense_transport",
            goalId = null,
            description = "Taxi",
            note = null
        )
        val addRes = repository.add(input)
        assertTrue(addRes is AppResult.Success)
        val tx = (addRes as AppResult.Success).value

        val updateInput = input.copy(amountMinor = 25000, description = "Uber")
        val updateRes = repository.update(tx.id, updateInput)
        assertTrue(updateRes is AppResult.Success)
        assertEquals(25000L, (updateRes as AppResult.Success).value.amountMinor)
        assertEquals("Uber", updateRes.value.description)

        val deleteRes = repository.delete(tx.id)
        assertTrue(deleteRes is AppResult.Success)
        assertEquals(null, repository.getById(tx.id))

        val restoreRes = repository.restore((deleteRes as AppResult.Success).value)
        assertTrue(restoreRes is AppResult.Success)
        val restored = repository.getById(tx.id)
        assertTrue(restored != null)
        assertEquals(25000L, restored?.amountMinor)
    }
}
