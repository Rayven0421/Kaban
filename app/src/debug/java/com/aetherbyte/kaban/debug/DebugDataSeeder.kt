package com.aetherbyte.kaban.debug

import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.domain.model.TransactionType
import java.time.LocalDate
import kotlin.random.Random

object DebugDataSeeder {

    fun seed(count: Int, seed: Long, database: KabanDatabase, today: LocalDate = LocalDate.now()) {
        val random = Random(seed)
        val transactionDao = database.transactionDao()
        val goalDao = database.savingsGoalDao()
        val categoryDao = database.categoryDao()

        val expenseCategories = categoryDao.getAll().filter { it.kind.name == "EXPENSE" }.map { it.id }
        val incomeCategories = categoryDao.getAll().filter { it.kind.name == "INCOME" && it.systemKey != "OPENING_BALANCE" }.map { it.id }

        val goals = listOf(
            SavingsGoalEntity(
                id = "debug_goal_1",
                name = "Debug Laptop",
                targetAmountMinor = 5000000,
                targetDate = today.plusMonths(6),
                colorArgb = -1,
                iconKey = "laptop",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            SavingsGoalEntity(
                id = "debug_goal_2",
                name = "Debug Emergency",
                targetAmountMinor = 2000000,
                targetDate = null,
                colorArgb = -1,
                iconKey = "shield",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            SavingsGoalEntity(
                id = "debug_goal_3",
                name = "Debug Vacation",
                targetAmountMinor = 1000000,
                targetDate = today.plusMonths(3),
                colorArgb = -1,
                iconKey = "flight",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        goalDao.insertAll(goals)
        val goalIds = goals.map { it.id }

        val transactions = ArrayList<TransactionEntity>(count)
        val nowMs = System.currentTimeMillis()

        for (i in 0 until count) {
            val daysAgo = random.nextLong(0, 365 * 3L)
            val occurredOn = today.minusDays(daysAgo)
            val amountMinor = random.nextLong(50, 500001)

            val roll = random.nextDouble()
            val tx: TransactionEntity
            if (roll < 0.70 && expenseCategories.isNotEmpty()) {
                val catId = expenseCategories[random.nextInt(expenseCategories.size)]
                tx = TransactionEntity(
                    id = "debug_tx_$i",
                    type = TransactionType.EXPENSE,
                    amountMinor = amountMinor,
                    occurredOn = occurredOn,
                    categoryId = catId,
                    goalId = null,
                    description = "Expense #$i",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            } else if (roll < 0.90 && incomeCategories.isNotEmpty()) {
                val catId = incomeCategories[random.nextInt(incomeCategories.size)]
                tx = TransactionEntity(
                    id = "debug_tx_$i",
                    type = TransactionType.INCOME,
                    amountMinor = amountMinor,
                    occurredOn = occurredOn,
                    categoryId = catId,
                    goalId = null,
                    description = "Income #$i",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            } else {
                val goalId = goalIds[random.nextInt(goalIds.size)]
                tx = TransactionEntity(
                    id = "debug_tx_$i",
                    type = TransactionType.SAVINGS_DEPOSIT,
                    amountMinor = amountMinor,
                    occurredOn = occurredOn,
                    categoryId = null,
                    goalId = goalId,
                    description = "Savings Deposit #$i",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            }
            transactions.add(tx)
        }

        transactions.chunked(1000).forEach { batch ->
            transactionDao.insertAll(batch)
        }
    }
}
