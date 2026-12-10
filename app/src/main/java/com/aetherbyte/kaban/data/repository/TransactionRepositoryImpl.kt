package com.aetherbyte.kaban.data.repository

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.data.mapper.toDomain
import com.aetherbyte.kaban.data.mapper.toEntity
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.DateRange
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.SortOrder
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionInput
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.model.TypeTotals
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.domain.validation.TransactionValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.util.ArrayList
import java.util.UUID
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val database: KabanDatabase,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    goalDao: SavingsGoalDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val preferencesRepository: PreferencesRepository,
    private val validator: TransactionValidator,
    private val clock: Clock
) : TransactionRepository {

    init {
        @Suppress("SENSELESS_COMPARISON")
        if (goalDao == null) {
            throw IllegalArgumentException()
        }
    }

    private class InsufficientSavedException : RuntimeException()

    private suspend fun <T> safeCallWithSavingsCheck(
        goalIdsToCheck: List<String?>,
        block: suspend () -> T
    ): AppResult<T> {
        return try {
            val result = database.withTransaction {
                val res = block()
                for (goalId in goalIdsToCheck.filterNotNull().distinct()) {
                    val saved = transactionDao.savedForGoal(goalId)
                    if (saved < 0) {
                        throw InsufficientSavedException()
                    }
                }
                res
            }
            AppResult.Success(result)
        } catch (_: InsufficientSavedException) {
            AppResult.Failure(AppError.Conflict(ConflictReason.INSUFFICIENT_SAVED))
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("Kaban", e.message ?: "IOException", e)
            AppResult.Failure(AppError.Storage)
        } catch (e: SQLiteException) {
            Log.e("Kaban", e.message ?: "SQLiteException", e)
            AppResult.Failure(AppError.Storage)
        } catch (e: Exception) {
            Log.e("Kaban", e.message ?: "Exception", e)
            AppResult.Failure(AppError.Unknown)
        }
    }

    private suspend fun validateInput(input: TransactionInput): AppResult<Unit> {
        val today = LocalDate.now(clock)
        val currency = preferencesRepository.preferences.first().let { prefs ->
            SupportedCurrencies.byCode(prefs.currencyCode)
        }
        val categoryKind = input.categoryId?.let { categoryDao.getById(it)?.kind }
        val issues = validator.validate(input, today, currency, categoryKind)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }
        return AppResult.Success(Unit)
    }

    override fun observeRecent(limit: Int): Flow<List<TransactionItem>> {
        return transactionDao.observeRecent(limit).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getById(id: String): Transaction? {
        return transactionDao.getById(id)?.toDomain()
    }

    override suspend fun add(input: TransactionInput): AppResult<Transaction> {
        val validationResult = validateInput(input)
        if (validationResult is AppResult.Failure) {
            return validationResult
        }

        val rowId = input.id ?: UUID.randomUUID().toString()
        if (input.id != null && transactionDao.getById(input.id) != null) {
            return AppResult.Failure(AppError.Storage)
        }

        val now = clock.millis()
        val entity = TransactionEntity(
            id = rowId,
            type = input.type,
            amountMinor = input.amountMinor!!,
            occurredOn = input.date!!,
            categoryId = input.categoryId,
            goalId = input.goalId,
            description = input.description,
            note = input.note,
            createdAt = now,
            updatedAt = now,
            syncPending = true
        )

        val result = safeCallWithSavingsCheck(listOf(input.goalId)) {
            transactionDao.insert(entity)
            entity
        }

        return when (result) {
            is AppResult.Success -> AppResult.Success(result.value.toDomain())
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
    }

    override suspend fun update(id: String, input: TransactionInput): AppResult<Transaction> {
        val existing = transactionDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        val validationResult = validateInput(input)
        if (validationResult is AppResult.Failure) {
            return validationResult
        }

        val now = clock.millis()
        val updatedEntity = existing.copy(
            type = input.type,
            amountMinor = input.amountMinor!!,
            occurredOn = input.date!!,
            categoryId = input.categoryId,
            goalId = input.goalId,
            description = input.description,
            note = input.note,
            updatedAt = now,
            syncPending = true
        )

        val result = safeCallWithSavingsCheck(listOf(existing.goalId, input.goalId)) {
            transactionDao.update(updatedEntity)
            updatedEntity
        }

        return when (result) {
            is AppResult.Success -> AppResult.Success(result.value.toDomain())
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
    }

    override suspend fun delete(id: String): AppResult<Transaction> {
        val existing = transactionDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        val now = clock.millis()
        val result = safeCallWithSavingsCheck(listOf(existing.goalId)) {
            database.withTransaction {
                transactionDao.deleteById(id)
                pendingDeletionDao.insert(PendingDeletionEntity("TRANSACTION", id, now))
            }
            existing
        }

        return when (result) {
            is AppResult.Success -> AppResult.Success(result.value.toDomain())
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
    }

    override suspend fun restore(transaction: Transaction): AppResult<Unit> {
        val entity = transaction.toEntity(syncPending = true)
        val result = safeCallWithSavingsCheck(listOf(transaction.goalId)) {
            transactionDao.insert(entity)
        }

        return when (result) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
    }

    private fun escapeSearchQuery(query: String): String {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return ""
        return trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    override fun observeHistory(filter: TransactionFilter): Flow<PagingData<TransactionItem>> {
        val typesEmpty = if (filter.types.isEmpty()) 1 else 0
        val typesList = ArrayList(filter.types) as java.util.List<TransactionType>
        val categoriesEmpty = if (filter.categoryIds.isEmpty()) 1 else 0
        val categoryIdsList = ArrayList(filter.categoryIds) as java.util.List<String>
        val hasRange = if (filter.dateRange != null) 1 else 0
        val start = filter.dateRange?.start ?: LocalDate.MIN
        val end = filter.dateRange?.end ?: LocalDate.MAX
        val query = escapeSearchQuery(filter.query)
        val minAmount = filter.minAmountMinor
        val maxAmount = filter.maxAmountMinor
        val sortCode = when (filter.sort) {
            SortOrder.DATE_DESC -> 0
            SortOrder.DATE_ASC -> 1
            SortOrder.AMOUNT_DESC -> 2
            SortOrder.AMOUNT_ASC -> 3
        }

        return Pager(
            config = PagingConfig(pageSize = 30, enablePlaceholders = false),
            pagingSourceFactory = {
                transactionDao.pagingSource(
                    typesEmpty = typesEmpty,
                    types = typesList,
                    categoriesEmpty = categoriesEmpty,
                    categoryIds = categoryIdsList,
                    hasRange = hasRange,
                    start = start,
                    end = end,
                    query = query,
                    minAmount = minAmount,
                    maxAmount = maxAmount,
                    sort = sortCode
                )
            }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override fun observeHistorySummary(filter: TransactionFilter): Flow<HistorySummary> {
        val typesEmpty = if (filter.types.isEmpty()) 1 else 0
        val typesList = ArrayList(filter.types) as java.util.List<TransactionType>
        val categoriesEmpty = if (filter.categoryIds.isEmpty()) 1 else 0
        val categoryIdsList = ArrayList(filter.categoryIds) as java.util.List<String>
        val hasRange = if (filter.dateRange != null) 1 else 0
        val start = filter.dateRange?.start ?: LocalDate.MIN
        val end = filter.dateRange?.end ?: LocalDate.MAX
        val query = escapeSearchQuery(filter.query)
        val minAmount = filter.minAmountMinor
        val maxAmount = filter.maxAmountMinor

        return transactionDao.observeHistorySummary(
            typesEmpty = typesEmpty,
            types = typesList,
            categoriesEmpty = categoriesEmpty,
            categoryIds = categoryIdsList,
            hasRange = hasRange,
            start = start,
            end = end,
            query = query,
            minAmount = minAmount,
            maxAmount = maxAmount
        ).map { it.toDomain() }
    }

    override fun observeByGoal(goalId: String): Flow<List<TransactionItem>> {
        return transactionDao.observeByGoal(goalId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeBalanceTotals(): Flow<TypeTotals> {
        return transactionDao.observeBalanceTotals().map { it.toDomain() }
    }

    override fun observePeriodTotals(range: DateRange): Flow<TypeTotals> {
        return transactionDao.observePeriodTotals(range.start, range.end).map { it.toDomain() }
    }

    override fun observeDailyExpenseTotals(range: DateRange): Flow<List<DailyTotal>> {
        return transactionDao.observeDailyExpenseTotals(range.start, range.end).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeExpenseByCategory(range: DateRange): Flow<List<CategoryTotal>> {
        return transactionDao.observeExpenseByCategory(range.start, range.end).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeExpenseTotal(range: DateRange, categoryId: String?): Flow<Long> {
        return transactionDao.observeExpenseTotal(range.start, range.end, categoryId)
    }

    override fun observeSavedByGoal(): Flow<Map<String, Long>> {
        return transactionDao.observeSavedByGoal().map { list ->
            list.associate { it.goalId to it.savedMinor }
        }
    }

    override suspend fun getInRange(range: DateRange): List<TransactionItem> {
        return transactionDao.getInRange(range.start, range.end).map { it.toDomain() }
    }
}
