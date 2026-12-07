package com.aetherbyte.kaban.fakes

import androidx.paging.PagingData
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

class FakeTransactionRepository(
    initialItems: List<TransactionItem> = emptyList(),
    private val fakeCategoryRepository: FakeCategoryRepository? = null
) : TransactionRepository {

    val itemsState = MutableStateFlow(initialItems)
    var failNext: AppError? = null

    private fun checkFailNext(): AppResult.Failure? {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return null
    }

    override fun observeRecent(limit: Int): Flow<List<TransactionItem>> {
        return itemsState.map { list ->
            list.sortedWith(
                compareByDescending<TransactionItem> { it.transaction.occurredOn }
                    .thenByDescending { it.transaction.createdAt }
            ).take(limit)
        }
    }

    override suspend fun getById(id: String): Transaction? {
        return itemsState.value.firstOrNull { it.transaction.id == id }?.transaction
    }

    override suspend fun add(input: TransactionInput): AppResult<Transaction> {
        checkFailNext()?.let { return it }

        val amount = input.amountMinor ?: 0L
        val date = input.date ?: LocalDate.now()

        // INV-06 check for savings withdrawal
        if (input.type == TransactionType.SAVINGS_WITHDRAWAL && input.goalId != null) {
            val currentSaved = getSavedForGoal(input.goalId)
            if (currentSaved < amount) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED))
            }
        }

        val category = input.categoryId?.let { fakeCategoryRepository?.getById(it) }
        val now = System.currentTimeMillis()
        val transaction = Transaction(
            id = UUID.randomUUID().toString(),
            type = input.type,
            amountMinor = amount,
            occurredOn = date,
            categoryId = input.categoryId,
            goalId = input.goalId,
            description = input.description.trim(),
            note = input.note?.trim()?.ifEmpty { null },
            createdAt = now,
            updatedAt = now
        )
        val item = TransactionItem(
            transaction = transaction,
            categoryName = category?.name,
            categoryColorArgb = category?.colorArgb,
            categoryIconKey = category?.iconKey,
            goalName = input.goalId?.let { "Goal $it" }
        )
        itemsState.value = itemsState.value + item
        return AppResult.Success(transaction)
    }

    override suspend fun update(id: String, input: TransactionInput): AppResult<Transaction> {
        checkFailNext()?.let { return it }

        val existingItem = itemsState.value.firstOrNull { it.transaction.id == id }
            ?: return AppResult.Failure(AppError.NotFound)

        val amount = input.amountMinor ?: existingItem.transaction.amountMinor
        val date = input.date ?: existingItem.transaction.occurredOn
        val category = input.categoryId?.let { fakeCategoryRepository?.getById(it) }
        val now = System.currentTimeMillis()

        val updatedTransaction = existingItem.transaction.copy(
            type = input.type,
            amountMinor = amount,
            occurredOn = date,
            categoryId = input.categoryId,
            goalId = input.goalId,
            description = input.description.trim(),
            note = input.note?.trim()?.ifEmpty { null },
            updatedAt = now
        )

        val updatedItem = TransactionItem(
            transaction = updatedTransaction,
            categoryName = category?.name ?: existingItem.categoryName,
            categoryColorArgb = category?.colorArgb ?: existingItem.categoryColorArgb,
            categoryIconKey = category?.iconKey ?: existingItem.categoryIconKey,
            goalName = input.goalId?.let { "Goal $it" }
        )

        // INV-06 check
        val tempState = itemsState.value.map { if (it.transaction.id == id) updatedItem else it }
        val affectedGoalId = input.goalId ?: existingItem.transaction.goalId
        if (affectedGoalId != null) {
            val saved = computeSavedForGoal(tempState, affectedGoalId)
            if (saved < 0) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED))
            }
        }

        itemsState.value = tempState
        return AppResult.Success(updatedTransaction)
    }

    override suspend fun delete(id: String): AppResult<Transaction> {
        checkFailNext()?.let { return it }

        val existingItem = itemsState.value.firstOrNull { it.transaction.id == id }
            ?: return AppResult.Failure(AppError.NotFound)

        val goalId = existingItem.transaction.goalId
        if (goalId != null) {
            val tempState = itemsState.value.filter { it.transaction.id != id }
            val saved = computeSavedForGoal(tempState, goalId)
            if (saved < 0) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED))
            }
        }

        itemsState.value = itemsState.value.filter { it.transaction.id != id }
        return AppResult.Success(existingItem.transaction)
    }

    override suspend fun restore(transaction: Transaction): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val category = transaction.categoryId?.let { fakeCategoryRepository?.getById(it) }
        val item = TransactionItem(
            transaction = transaction,
            categoryName = category?.name,
            categoryColorArgb = category?.colorArgb,
            categoryIconKey = category?.iconKey,
            goalName = transaction.goalId?.let { "Goal $it" }
        )
        itemsState.value = itemsState.value + item
        return AppResult.Success(Unit)
    }

    override fun observeHistory(filter: TransactionFilter): Flow<PagingData<TransactionItem>> {
        return itemsState.map { list ->
            val filtered = filterItems(list, filter)
            PagingData.from(filtered)
        }
    }

    override fun observeHistorySummary(filter: TransactionFilter): Flow<HistorySummary> {
        return itemsState.map { list ->
            val filtered = filterItems(list, filter)
            val income = filtered.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amountMinor }
            val expense = filtered.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amountMinor }
            HistorySummary(count = filtered.size, incomeMinor = income, expenseMinor = expense)
        }
    }

    override fun observeByGoal(goalId: String): Flow<List<TransactionItem>> {
        return itemsState.map { list ->
            list.filter { it.transaction.goalId == goalId }
        }
    }

    override fun observeBalanceTotals(): Flow<TypeTotals> {
        return itemsState.map { list ->
            val income = list.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amountMinor }
            val expense = list.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amountMinor }
            val deposit = list.filter { it.transaction.type == TransactionType.SAVINGS_DEPOSIT }.sumOf { it.transaction.amountMinor }
            val withdrawal = list.filter { it.transaction.type == TransactionType.SAVINGS_WITHDRAWAL }.sumOf { it.transaction.amountMinor }
            TypeTotals(incomeMinor = income, expenseMinor = expense, depositMinor = deposit, withdrawalMinor = withdrawal)
        }
    }

    override fun observePeriodTotals(range: DateRange): Flow<TypeTotals> {
        return itemsState.map { list ->
            val inRange = list.filter { it.transaction.occurredOn >= range.start && it.transaction.occurredOn <= range.end }
            val income = inRange.filter { it.transaction.type == TransactionType.INCOME && it.transaction.categoryId != "cat_income_opening" }.sumOf { it.transaction.amountMinor }
            val expense = inRange.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amountMinor }
            val deposit = inRange.filter { it.transaction.type == TransactionType.SAVINGS_DEPOSIT }.sumOf { it.transaction.amountMinor }
            val withdrawal = inRange.filter { it.transaction.type == TransactionType.SAVINGS_WITHDRAWAL }.sumOf { it.transaction.amountMinor }
            TypeTotals(incomeMinor = income, expenseMinor = expense, depositMinor = deposit, withdrawalMinor = withdrawal)
        }
    }

    override fun observeDailyExpenseTotals(range: DateRange): Flow<List<DailyTotal>> {
        return itemsState.map { list ->
            list.filter { it.transaction.type == TransactionType.EXPENSE && it.transaction.occurredOn >= range.start && it.transaction.occurredOn <= range.end }
                .groupBy { it.transaction.occurredOn }
                .map { (date, items) -> DailyTotal(date, items.sumOf { it.transaction.amountMinor }) }
                .sortedBy { it.date }
        }
    }

    override fun observeExpenseByCategory(range: DateRange): Flow<List<CategoryTotal>> {
        return itemsState.map { list ->
            list.filter { it.transaction.type == TransactionType.EXPENSE && it.transaction.occurredOn >= range.start && it.transaction.occurredOn <= range.end && it.transaction.categoryId != null }
                .groupBy { it.transaction.categoryId!! }
                .map { (catId, items) ->
                    val first = items.first()
                    CategoryTotal(
                        categoryId = catId,
                        name = first.categoryName ?: "Category",
                        colorArgb = first.categoryColorArgb ?: -1,
                        iconKey = first.categoryIconKey ?: "category",
                        amountMinor = items.sumOf { it.transaction.amountMinor },
                        transactionCount = items.size
                    )
                }
                .sortedByDescending { it.amountMinor }
        }
    }

    override fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long> {
        return itemsState.map { list ->
            list.filter { it.transaction.type == TransactionType.EXPENSE && it.transaction.occurredOn >= range.start && it.transaction.occurredOn <= range.end && (categoryId == null || it.transaction.categoryId == categoryId) }
                .sumOf { it.transaction.amountMinor }
        }
    }

    override fun observeSavedByGoal(): Flow<Map<String, Long>> {
        return itemsState.map { list ->
            list.filter { it.transaction.goalId != null }
                .groupBy { it.transaction.goalId!! }
                .mapValues { (_, items) ->
                    val deposits = items.filter { it.transaction.type == TransactionType.SAVINGS_DEPOSIT }.sumOf { it.transaction.amountMinor }
                    val withdrawals = items.filter { it.transaction.type == TransactionType.SAVINGS_WITHDRAWAL }.sumOf { it.transaction.amountMinor }
                    deposits - withdrawals
                }
        }
    }

    override suspend fun getInRange(range: DateRange): List<TransactionItem> {
        return itemsState.value.filter { it.transaction.occurredOn >= range.start && it.transaction.occurredOn <= range.end }
    }

    fun deleteByGoalId(goalId: String) {
        itemsState.value = itemsState.value.filter { it.transaction.goalId != goalId }
    }

    private fun getSavedForGoal(goalId: String): Long {
        return computeSavedForGoal(itemsState.value, goalId)
    }

    private fun computeSavedForGoal(list: List<TransactionItem>, goalId: String): Long {
        val deposits = list.filter { it.transaction.goalId == goalId && it.transaction.type == TransactionType.SAVINGS_DEPOSIT }.sumOf { it.transaction.amountMinor }
        val withdrawals = list.filter { it.transaction.goalId == goalId && it.transaction.type == TransactionType.SAVINGS_WITHDRAWAL }.sumOf { it.transaction.amountMinor }
        return deposits - withdrawals
    }

    private fun filterItems(list: List<TransactionItem>, filter: TransactionFilter): List<TransactionItem> {
        return list.filter { item ->
            val t = item.transaction
            if (filter.types.isNotEmpty() && t.type !in filter.types) return@filter false
            if (filter.categoryIds.isNotEmpty() && t.categoryId !in filter.categoryIds) return@filter false
            if (filter.dateRange != null && (t.occurredOn < filter.dateRange.start || t.occurredOn > filter.dateRange.end)) return@filter false
            if (filter.minAmountMinor != null && t.amountMinor < filter.minAmountMinor) return@filter false
            if (filter.maxAmountMinor != null && t.amountMinor > filter.maxAmountMinor) return@filter false
            if (filter.query.isNotBlank()) {
                val q = filter.query.lowercase()
                val desc = t.description.lowercase()
                val cat = item.categoryName?.lowercase() ?: ""
                val goal = item.goalName?.lowercase() ?: ""
                if (!desc.contains(q) && !cat.contains(q) && !goal.contains(q)) return@filter false
            }
            true
        }
    }
}
