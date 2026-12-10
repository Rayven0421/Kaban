package com.aetherbyte.kaban.data.repository

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.room.withTransaction
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.BudgetDao
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import com.aetherbyte.kaban.data.mapper.toDomain
import com.aetherbyte.kaban.domain.calc.BudgetCalculator
import com.aetherbyte.kaban.domain.calc.PeriodResolver
import com.aetherbyte.kaban.domain.model.Budget
import com.aetherbyte.kaban.domain.model.BudgetInput
import com.aetherbyte.kaban.domain.model.BudgetPeriodType
import com.aetherbyte.kaban.domain.model.BudgetProgress
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.validation.BudgetValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.io.IOException
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetRepositoryImpl @Inject constructor(
    private val database: KabanDatabase,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val preferencesRepository: PreferencesRepository,
    private val validator: BudgetValidator,
    private val calculator: BudgetCalculator,
    private val clock: Clock
) : BudgetRepository {

    private suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> {
        return try {
            AppResult.Success(block())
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

    private suspend fun getCurrency(): CurrencyInfo {
        val prefs = preferencesRepository.preferences.first()
        return SupportedCurrencies.byCode(prefs.currencyCode)
    }

    override fun observeProgress(month: YearMonth): Flow<List<BudgetProgress>> {
        val monthRange = PeriodResolver.monthRange(month)
        val today = LocalDate.now(clock)
        return budgetDao.observeCovering(monthRange.start, monthRange.end).flatMapLatest { entities ->
            val budgets = entities.map { it.toDomain() }
            if (budgets.isEmpty()) {
                flowOf(emptyList())
            } else {
                val categoriesFlow = categoryDao.observeAll()
                val expenseFlows = budgets.map { budget ->
                    transactionDao.observeExpenseTotal(monthRange.start, monthRange.end, budget.categoryId)
                }
                combine(listOf(categoriesFlow) + expenseFlows) { args ->
                    @Suppress("UNCHECKED_CAST")
                    val categories = args[0] as List<CategoryEntity>
                    val catMap = categories.associateBy { it.id }
                    val progressList = budgets.mapIndexed { index, budget ->
                        val spent = args[index + 1] as Long
                        val cat = budget.categoryId?.let { catMap[it] }
                        calculator.progress(
                            budget = budget,
                            categoryName = cat?.name,
                            categoryColorArgb = cat?.colorArgb,
                            categoryIconKey = cat?.iconKey,
                            categoryIconColorArgb = cat?.iconColorArgb,
                            spentMinor = spent,
                            month = month,
                            today = today
                        )
                    }
                    progressList.sortedWith(
                        compareBy<BudgetProgress> { it.budget.categoryId != null }
                            .thenByDescending { it.fractionUsed }
                    )
                }
            }
        }
    }

    override suspend fun getById(id: String): Budget? {
        return budgetDao.getById(id)?.toDomain()
    }

    override suspend fun create(input: BudgetInput): AppResult<Budget> {
        val currency = getCurrency()
        val issues = validator.validate(input, currency)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        val startDate = if (input.periodType == BudgetPeriodType.MONTHLY) {
            val baseDate = input.startDate ?: LocalDate.now(clock)
            baseDate.withDayOfMonth(1)
        } else {
            requireNotNull(input.startDate)
        }

        val endDate = if (input.periodType == BudgetPeriodType.MONTHLY) null else input.endDate

        val overlapCount = budgetDao.countMonthlyOverlap(
            categoryId = input.categoryId,
            newStart = startDate,
            newEnd = endDate,
            excludeId = ""
        )
        if (overlapCount > 0) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.BUDGET_OVERLAP))
        }

        return safeCall {
            val now = clock.millis()
            val entity = BudgetEntity(
                id = UUID.randomUUID().toString(),
                periodType = input.periodType,
                categoryId = input.categoryId,
                amountMinor = input.amountMinor!!,
                startDate = startDate,
                endDate = endDate,
                createdAt = now,
                updatedAt = now,
                syncPending = true
            )
            budgetDao.insert(entity)
            entity.toDomain()
        }
    }

    override suspend fun changeMonthlyAmount(id: String, newAmountMinor: Long, effectiveMonth: YearMonth): AppResult<Unit> {
        val existing = budgetDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (existing.periodType != BudgetPeriodType.MONTHLY) {
            return AppResult.Failure(AppError.Unknown)
        }

        val startMonth = YearMonth.from(existing.startDate)
        val now = clock.millis()

        return safeCall {
            database.withTransaction {
                if (effectiveMonth <= startMonth) {
                    val updated = existing.copy(
                        amountMinor = newAmountMinor,
                        updatedAt = now,
                        syncPending = true
                    )
                    budgetDao.update(updated)
                } else {
                    val prevMonthEnd = effectiveMonth.minusMonths(1).atEndOfMonth()
                    val oldUpdated = existing.copy(
                        endDate = prevMonthEnd,
                        updatedAt = now,
                        syncPending = true
                    )
                    budgetDao.update(oldUpdated)

                    val newEntity = BudgetEntity(
                        id = UUID.randomUUID().toString(),
                        periodType = BudgetPeriodType.MONTHLY,
                        categoryId = existing.categoryId,
                        amountMinor = newAmountMinor,
                        startDate = effectiveMonth.atDay(1),
                        endDate = existing.endDate,
                        createdAt = now,
                        updatedAt = now,
                        syncPending = true
                    )
                    budgetDao.insert(newEntity)
                }
            }
        }
    }

    override suspend fun updateCustom(id: String, input: BudgetInput): AppResult<Budget> {
        val existing = budgetDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (existing.periodType != BudgetPeriodType.CUSTOM) {
            return AppResult.Failure(AppError.Unknown)
        }

        val currency = getCurrency()
        val issues = validator.validate(input, currency)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        return safeCall {
            val now = clock.millis()
            val updated = existing.copy(
                amountMinor = input.amountMinor ?: existing.amountMinor,
                startDate = input.startDate ?: existing.startDate,
                endDate = input.endDate ?: existing.endDate,
                updatedAt = now,
                syncPending = true
            )
            budgetDao.update(updated)
            updated.toDomain()
        }
    }

    override suspend fun endMonthly(id: String, fromMonth: YearMonth): AppResult<Unit> {
        val existing = budgetDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (existing.periodType != BudgetPeriodType.MONTHLY) {
            return AppResult.Failure(AppError.Unknown)
        }

        val startMonth = YearMonth.from(existing.startDate)
        val now = clock.millis()

        return safeCall {
            database.withTransaction {
                if (fromMonth <= startMonth) {
                    budgetDao.deleteById(id)
                    pendingDeletionDao.insert(PendingDeletionEntity("BUDGET", id, now))
                } else {
                    val prevMonthEnd = fromMonth.minusMonths(1).atEndOfMonth()
                    val updated = existing.copy(
                        endDate = prevMonthEnd,
                        updatedAt = now,
                        syncPending = true
                    )
                    budgetDao.update(updated)
                }
            }
        }
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        budgetDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        val now = clock.millis()
        return safeCall {
            database.withTransaction {
                budgetDao.deleteById(id)
                pendingDeletionDao.insert(PendingDeletionEntity("BUDGET", id, now))
            }
        }
    }
}
