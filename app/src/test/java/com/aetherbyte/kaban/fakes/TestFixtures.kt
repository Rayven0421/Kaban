package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.data.local.DefaultCategories
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

object TestFixtures {

    val FX_TODAY: LocalDate = LocalDate.of(2026, 11, 20)
    val FX_MONTH: YearMonth = YearMonth.of(2026, 11)
    const val FX_CURRENCY: String = "PHP"

    private fun defaultName(id: String): String = when (id) {
        "cat_expense_food" -> "Food & Dining"
        "cat_expense_transport" -> "Transport"
        "cat_expense_bills" -> "Bills & Utilities"
        "cat_expense_shopping" -> "Shopping"
        "cat_expense_health" -> "Health & Medical"
        "cat_expense_entertainment" -> "Entertainment"
        "cat_expense_education" -> "Education"
        "cat_expense_other" -> "Other Expenses"
        "cat_income_salary" -> "Salary & Wages"
        "cat_income_allowance" -> "Allowance"
        "cat_income_business" -> "Business & Freelance"
        "cat_income_gifts" -> "Gifts & Grants"
        "cat_income_other" -> "Other Income"
        "cat_income_opening" -> "Opening balance"
        else -> "Category"
    }

    val defaultCategories: List<Category> = DefaultCategories.rows.map { row ->
        Category(
            id = row.id,
            name = defaultName(row.id),
            kind = row.kind,
            colorArgb = row.colorArgb,
            iconKey = row.iconKey,
            systemKey = row.systemKey,
            isArchived = false,
            sortOrder = row.sortOrder,
            createdAt = 1000L,
            updatedAt = 1000L
        )
    }

    val goalLaptop = SavingsGoal(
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

    val goalEmergency = SavingsGoal(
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

    val goals: List<SavingsGoal> = listOf(goalLaptop, goalEmergency)

    val budgetOverall = Budget(
        id = "budget_overall",
        periodType = BudgetPeriodType.MONTHLY,
        categoryId = null,
        amountMinor = 500000,
        startDate = LocalDate.of(2026, 11, 1),
        endDate = null,
        createdAt = 1000,
        updatedAt = 1000
    )

    val budgetFood = Budget(
        id = "budget_food",
        periodType = BudgetPeriodType.MONTHLY,
        categoryId = "cat_expense_food",
        amountMinor = 100000,
        startDate = LocalDate.of(2026, 11, 1),
        endDate = null,
        createdAt = 2000,
        updatedAt = 2000
    )

    val budgets: List<Budget> = listOf(budgetOverall, budgetFood)

    val fixtureInputs: List<TransactionInput> = listOf(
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

    val fixtureTransactions: List<Transaction> = fixtureInputs.mapIndexed { index, input ->
        Transaction(
            id = "tx_${index + 1}",
            type = input.type,
            amountMinor = input.amountMinor!!,
            occurredOn = input.date!!,
            categoryId = input.categoryId,
            goalId = input.goalId,
            description = input.description,
            note = input.note,
            createdAt = 1000L + index,
            updatedAt = 1000L + index
        )
    }

    val fixtureItems: List<TransactionItem> = fixtureTransactions.map { tx ->
        val cat = defaultCategories.firstOrNull { it.id == tx.categoryId }
        val goal = goals.firstOrNull { it.id == tx.goalId }
        TransactionItem(
            transaction = tx,
            categoryName = cat?.name,
            categoryColorArgb = cat?.colorArgb,
            categoryIconKey = cat?.iconKey,
            goalName = goal?.name
        )
    }

    fun generateRows(count: Int, seed: Long = 42L): List<TransactionInput> {
        val random = Random(seed)
        val categories = listOf("cat_expense_food", "cat_expense_transport", "cat_expense_bills", "cat_expense_shopping")
        val result = ArrayList<TransactionInput>(count)

        for (i in 0 until count) {
            val day = random.nextInt(1, 29)
            val date = LocalDate.of(2026, 11, day)
            val amount = (random.nextInt(100, 50000) * 100).toLong()
            val cat = categories[random.nextInt(categories.size)]
            result.add(
                TransactionInput(
                    type = TransactionType.EXPENSE,
                    amountMinor = amount,
                    date = date,
                    categoryId = cat,
                    description = "Synthetic expense #$i"
                )
            )
        }
        return result
    }
}
