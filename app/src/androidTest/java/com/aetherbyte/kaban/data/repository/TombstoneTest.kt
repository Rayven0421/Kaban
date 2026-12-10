package com.aetherbyte.kaban.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TombstoneTest {

    private lateinit var database: KabanDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var transactionDao: TransactionDao
    private lateinit var savingsGoalDao: SavingsGoalDao
    private lateinit var pendingDeletionDao: PendingDeletionDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            KabanDatabase::class.java
        ).allowMainThreadQueries().build()
        categoryDao = database.categoryDao()
        transactionDao = database.transactionDao()
        savingsGoalDao = database.savingsGoalDao()
        pendingDeletionDao = database.pendingDeletionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInv23SyncPendingOnInsert() {
        val cat = com.aetherbyte.kaban.data.local.entity.CategoryEntity(
            id = "cat_1",
            name = "Test",
            kind = CategoryKind.EXPENSE,
            colorArgb = 0,
            iconKey = "icon",
            sortOrder = 1,
            createdAt = 1000L,
            updatedAt = 1000L,
            syncPending = true
        )
        categoryDao.insert(cat)
        val rows = categoryDao.pendingRows()
        assertEquals(1, rows.size)
        assertTrue(rows[0].syncPending)

        categoryDao.markSynced("cat_1", 1000L)
        assertEquals(0, categoryDao.pendingRows().size)

        // Test markSynced does nothing when updated_at changed
        val updatedCat = cat.copy(updatedAt = 2000L, syncPending = true)
        categoryDao.update(updatedCat)
        categoryDao.markSynced("cat_1", 1000L) // should not clear because updatedAt is 2000L
        assertEquals(1, categoryDao.pendingRows().size)
    }

    @Test
    fun testGoalDeletionTombstonesCascade() {
        val goal = SavingsGoalEntity(
            id = "goal_1",
            name = "Vacation",
            targetAmountMinor = 10000L,
            colorArgb = 0,
            iconKey = "icon",
            createdAt = 1000L,
            updatedAt = 1000L
        )
        savingsGoalDao.insert(goal)

        for (i in 1..3) {
            val tx = TransactionEntity(
                id = "tx_$i",
                type = TransactionType.SAVINGS_DEPOSIT,
                amountMinor = 1000L,
                occurredOn = LocalDate.now(),
                goalId = "goal_1",
                description = "Deposit $i",
                createdAt = 1000L,
                updatedAt = 1000L
            )
            transactionDao.insert(tx)
        }

        database.runInTransaction {
            val txIds = transactionDao.getTransactionIdsForGoal("goal_1")
            savingsGoalDao.deleteById("goal_1")
            pendingDeletionDao.insert(com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity("GOAL", "goal_1", 2000L))
            for (txId in txIds) {
                pendingDeletionDao.insert(com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity("TRANSACTION", txId, 2000L))
            }
        }

        val deletions = pendingDeletionDao.getAll()
        assertEquals(4, deletions.size)
    }
}
