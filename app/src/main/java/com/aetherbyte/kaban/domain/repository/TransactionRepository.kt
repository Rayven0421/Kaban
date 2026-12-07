package com.aetherbyte.kaban.domain.repository

import androidx.paging.PagingData
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TypeTotals
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeRecent(limit: Int): Flow<List<TransactionItem>>
    suspend fun getById(id: String): Transaction?
    suspend fun add(input: TransactionInput): AppResult<Transaction>
    suspend fun update(id: String, input: TransactionInput): AppResult<Transaction>
    suspend fun delete(id: String): AppResult<Transaction>
    suspend fun restore(transaction: Transaction): AppResult<Unit>
    fun observeHistory(filter: TransactionFilter): Flow<PagingData<TransactionItem>>
    fun observeHistorySummary(filter: TransactionFilter): Flow<HistorySummary>
    fun observeByGoal(goalId: String): Flow<List<TransactionItem>>
    fun observeBalanceTotals(): Flow<TypeTotals>
    fun observePeriodTotals(range: DateRange): Flow<TypeTotals>
    fun observeDailyExpenseTotals(range: DateRange): Flow<List<DailyTotal>>
    fun observeExpenseByCategory(range: DateRange): Flow<List<CategoryTotal>>
    fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long>
    fun observeSavedByGoal(): Flow<Map<String, Long>>
    suspend fun getInRange(range: DateRange): List<TransactionItem>
}
