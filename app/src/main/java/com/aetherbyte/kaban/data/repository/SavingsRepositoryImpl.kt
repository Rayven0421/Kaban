package com.aetherbyte.kaban.data.repository

import androidx.room.withTransaction
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.dao.SavingsGoalDao
import com.aetherbyte.kaban.data.local.dao.TransactionDao
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.data.mapper.toDomain
import com.aetherbyte.kaban.domain.calc.GoalCalculator
import com.aetherbyte.kaban.domain.model.GoalInput
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.validation.GoalValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class SavingsRepositoryImpl @Inject constructor(
    private val database: KabanDatabase,
    private val savingsGoalDao: SavingsGoalDao,
    private val transactionDao: TransactionDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val preferencesRepository: PreferencesRepository,
    private val validator: GoalValidator,
    private val calculator: GoalCalculator,
    private val clock: Clock
) : SavingsRepository {

    override fun observeGoals(includeArchived: Boolean): Flow<List<GoalProgress>> {
        return combine(
            savingsGoalDao.observeAll(),
            transactionDao.observeSavedByGoal()
        ) { goals, savedRows ->
            val savedMap = savedRows.associate { it.goalId to it.savedMinor }
            val today = LocalDate.now(clock)
            goals.map { entity ->
                val domainGoal = entity.toDomain()
                val savedMinor = savedMap[domainGoal.id] ?: 0L
                calculator.progress(domainGoal, savedMinor, today)
            }.filter { progress ->
                includeArchived || !progress.goal.isArchived
            }
        }
    }

    override fun observeGoal(id: String): Flow<GoalProgress?> {
        return combine(
            savingsGoalDao.observeById(id),
            transactionDao.observeSavedByGoal()
        ) { goalEntity, savedRows ->
            if (goalEntity == null) null
            else {
                val savedMap = savedRows.associate { it.goalId to it.savedMinor }
                val domainGoal = goalEntity.toDomain()
                val savedMinor = savedMap[id] ?: 0L
                calculator.progress(domainGoal, savedMinor, LocalDate.now(clock))
            }
        }
    }

    override suspend fun getGoal(id: String): SavingsGoal? {
        return savingsGoalDao.getById(id)?.toDomain()
    }

    override suspend fun create(input: GoalInput): AppResult<SavingsGoal> {
        val currencyCode = preferencesRepository.preferences.first().currencyCode
        val currency = SupportedCurrencies.byCode(currencyCode)
        val today = LocalDate.now(clock)

        val issues = validator.validate(input, today, currency)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        val trimmedName = input.name.trim()
        if (savingsGoalDao.countByName(trimmedName) > 0) {
            return AppResult.Failure(
                AppError.Validation(
                    listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE))
                )
            )
        }

        return safeCall {
            val now = clock.millis()
            val entity = SavingsGoalEntity(
                id = UUID.randomUUID().toString(),
                name = trimmedName,
                targetAmountMinor = input.targetAmountMinor!!,
                targetDate = input.targetDate,
                description = input.description?.trim()?.ifEmpty { null },
                colorArgb = input.colorArgb,
                iconColorArgb = input.iconColorArgb,
                iconKey = input.iconKey,
                isArchived = false,
                createdAt = now,
                updatedAt = now,
                syncPending = true
            )
            savingsGoalDao.insert(entity)
            entity.toDomain()
        }
    }

    override suspend fun update(id: String, input: GoalInput): AppResult<SavingsGoal> {
        val existing = savingsGoalDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        val currencyCode = preferencesRepository.preferences.first().currencyCode
        val currency = SupportedCurrencies.byCode(currencyCode)
        val today = LocalDate.now(clock)

        val issues = validator.validate(input, today, currency)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        val trimmedName = input.name.trim()
        if (savingsGoalDao.countByName(trimmedName, excludeId = id) > 0) {
            return AppResult.Failure(
                AppError.Validation(
                    listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE))
                )
            )
        }

        return safeCall {
            val now = clock.millis()
            val updated = existing.copy(
                name = trimmedName,
                targetAmountMinor = input.targetAmountMinor!!,
                targetDate = input.targetDate,
                description = input.description?.trim()?.ifEmpty { null },
                colorArgb = input.colorArgb,
                iconColorArgb = input.iconColorArgb,
                iconKey = input.iconKey,
                updatedAt = now,
                syncPending = true
            )
            savingsGoalDao.update(updated)
            updated.toDomain()
        }
    }

    override suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit> {
        val existing = savingsGoalDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        return safeCall {
            if (existing.isArchived != archived) {
                val updated = existing.copy(
                    isArchived = archived,
                    updatedAt = clock.millis(),
                    syncPending = true
                )
                savingsGoalDao.update(updated)
            }
        }
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        if (savingsGoalDao.getById(id) == null) {
            return AppResult.Failure(AppError.NotFound)
        }

        val now = clock.millis()
        return safeCall {
            database.withTransaction {
                val txIds = transactionDao.getTransactionIdsForGoal(id)
                savingsGoalDao.deleteById(id)
                pendingDeletionDao.insert(PendingDeletionEntity("GOAL", id, now))
                for (txId in txIds) {
                    pendingDeletionDao.insert(PendingDeletionEntity("TRANSACTION", txId, now))
                }
            }
        }
    }
}
