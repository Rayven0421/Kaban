package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class FakeBudgetRepository(
    initialBudgets: List<Budget> = emptyList(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val fakeTransactionRepository: FakeTransactionRepository? = null,
    private val fakeCategoryRepository: FakeCategoryRepository? = null
) : BudgetRepository {

    val budgetsState = MutableStateFlow(initialBudgets)
    var failNext: AppError? = null
    private val calculator = BudgetCalculator()

    private fun checkFailNext(): AppResult.Failure? {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return null
    }

    override fun observeProgress(month: YearMonth): Flow<List<BudgetProgress>> {
        val today = LocalDate.now(clock)
        val monthStart = month.atDay(1)
        val monthEnd = month.atEndOfMonth()

        val txFlow = fakeTransactionRepository?.itemsState ?: MutableStateFlow(emptyList())
        val catFlow = fakeCategoryRepository?.categoriesState ?: MutableStateFlow(emptyList())

        return combine(budgetsState, txFlow, catFlow) { budgets, txs, cats ->
            val error = failNext
            if (error != null) {
                failNext = null
                throw IllegalStateException("Budget Error")
            }

            val covering = budgets.filter { b ->
                val end = b.endDate ?: LocalDate.MAX
                b.startDate <= monthEnd && end >= monthStart
            }

            covering.map { budget ->
                val catId = budget.categoryId
                val spent = txs.filter { t ->
                    val date = t.transaction.occurredOn
                    date >= monthStart && date <= monthEnd &&
                        t.transaction.type == TransactionType.EXPENSE &&
                        (catId == null || t.transaction.categoryId == catId)
                }.sumOf { it.transaction.amountMinor }

                val cat = if (catId != null) cats.firstOrNull { it.id == catId } else null
                val catName = cat?.name
                val catColor = cat?.colorArgb
                val catIcon = cat?.iconKey

                calculator.progress(
                    budget = budget,
                    categoryName = catName,
                    categoryColorArgb = catColor,
                    categoryIconKey = catIcon,
                    spentMinor = spent,
                    month = month,
                    today = today
                )
            }.sortedWith(
                compareBy<BudgetProgress> { if (it.budget.categoryId == null) 0 else 1 }
                    .thenByDescending { it.fractionUsed }
            )
        }
    }

    override suspend fun getById(id: String): Budget? {
        return budgetsState.value.firstOrNull { it.id == id }
    }

    override suspend fun create(input: BudgetInput): AppResult<Budget> {
        checkFailNext()?.let { return it }

        val startDate = input.startDate ?: LocalDate.now(clock)

        if (input.periodType == BudgetPeriodType.MONTHLY) {
            val startMonth = YearMonth.from(startDate)
            val monthStart = startMonth.atDay(1)
            val monthEnd = startMonth.atEndOfMonth()
            val overlap = budgetsState.value.any { b ->
                b.periodType == BudgetPeriodType.MONTHLY &&
                    b.categoryId == input.categoryId &&
                    b.startDate <= monthEnd && (b.endDate == null || b.endDate >= monthStart)
            }
            if (overlap) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.BUDGET_OVERLAP))
            }
        }

        val now = clock.millis()
        val budget = Budget(
            id = UUID.randomUUID().toString(),
            periodType = input.periodType,
            categoryId = input.categoryId,
            amountMinor = input.amountMinor ?: 0L,
            startDate = if (input.periodType == BudgetPeriodType.MONTHLY) startDate.withDayOfMonth(1) else startDate,
            endDate = if (input.periodType == BudgetPeriodType.MONTHLY) null else input.endDate,
            createdAt = now,
            updatedAt = now
        )
        budgetsState.value = budgetsState.value + budget
        return AppResult.Success(budget)
    }

    override suspend fun changeMonthlyAmount(id: String, newAmountMinor: Long, effectiveMonth: YearMonth): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        val startMonth = YearMonth.from(existing.startDate)

        if (effectiveMonth <= startMonth) {
            val updated = existing.copy(amountMinor = newAmountMinor, updatedAt = clock.millis())
            budgetsState.value = budgetsState.value.map { if (it.id == id) updated else it }
        } else {
            val endOfPrevMonth = effectiveMonth.minusMonths(1).atEndOfMonth()
            val updatedOld = existing.copy(endDate = endOfPrevMonth, updatedAt = clock.millis())
            val now = clock.millis()
            val newBudget = Budget(
                id = UUID.randomUUID().toString(),
                periodType = BudgetPeriodType.MONTHLY,
                categoryId = existing.categoryId,
                amountMinor = newAmountMinor,
                startDate = effectiveMonth.atDay(1),
                endDate = existing.endDate,
                createdAt = now,
                updatedAt = now
            )
            budgetsState.value = budgetsState.value.map { if (it.id == id) updatedOld else it } + newBudget
        }
        return AppResult.Success(Unit)
    }

    override suspend fun updateCustom(id: String, input: BudgetInput): AppResult<Budget> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        val updated = existing.copy(
            amountMinor = input.amountMinor ?: existing.amountMinor,
            startDate = input.startDate ?: existing.startDate,
            endDate = input.endDate ?: existing.endDate,
            updatedAt = clock.millis()
        )
        budgetsState.value = budgetsState.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }

    override suspend fun endMonthly(id: String, fromMonth: YearMonth): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        val startMonth = YearMonth.from(existing.startDate)

        if (fromMonth <= startMonth) {
            budgetsState.value = budgetsState.value.filter { it.id != id }
        } else {
            val endOfPrevMonth = fromMonth.minusMonths(1).atEndOfMonth()
            val updated = existing.copy(endDate = endOfPrevMonth, updatedAt = clock.millis())
            budgetsState.value = budgetsState.value.map { if (it.id == id) updated else it }
        }
        return AppResult.Success(Unit)
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        checkFailNext()?.let { return it }

        if (getById(id) == null) return AppResult.Failure(AppError.NotFound)
        budgetsState.value = budgetsState.value.filter { it.id != id }
        return AppResult.Success(Unit)
    }
}
