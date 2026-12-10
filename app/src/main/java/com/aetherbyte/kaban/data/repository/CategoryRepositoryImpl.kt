package com.aetherbyte.kaban.data.repository

import androidx.room.withTransaction
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.local.KabanDatabase
import com.aetherbyte.kaban.data.local.dao.CategoryDao
import com.aetherbyte.kaban.data.local.dao.PendingDeletionDao
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import com.aetherbyte.kaban.data.mapper.toDomain
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.CategoryUsage
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.validation.CategoryValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.util.UUID
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val database: KabanDatabase,
    private val categoryDao: CategoryDao,
    private val pendingDeletionDao: PendingDeletionDao,
    private val validator: CategoryValidator,
    private val clock: Clock
) : CategoryRepository {

    override fun observeAll(includeArchived: Boolean): Flow<List<Category>> {
        return categoryDao.observeAll().map { list ->
            list.map { it.toDomain() }
                .filter { includeArchived || !it.isArchived }
        }
    }

    override fun observeByKind(kind: CategoryKind, includeArchived: Boolean): Flow<List<Category>> {
        return categoryDao.observeAll().map { list ->
            list.map { it.toDomain() }
                .filter { it.kind == kind && (includeArchived || !it.isArchived) }
        }
    }

    override suspend fun getById(id: String): Category? {
        return categoryDao.getById(id)?.toDomain()
    }

    override suspend fun add(input: CategoryInput): AppResult<Category> {
        val issues = validator.validate(input)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }
        val trimmedName = input.name.trim()
        if (categoryDao.countByName(input.kind, trimmedName) > 0) {
            return AppResult.Failure(
                AppError.Validation(
                    listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE))
                )
            )
        }
        return safeCall {
            val sortOrder = (categoryDao.maxSortOrder() ?: 0) + 1
            val now = clock.millis()
            val entity = CategoryEntity(
                id = UUID.randomUUID().toString(),
                name = trimmedName,
                kind = input.kind,
                colorArgb = input.colorArgb,
                iconColorArgb = input.iconColorArgb,
                iconKey = input.iconKey,
                systemKey = null,
                isArchived = false,
                sortOrder = sortOrder,
                createdAt = now,
                updatedAt = now,
                syncPending = true
            )
            categoryDao.insert(entity)
            entity.toDomain()
        }
    }

    override suspend fun update(id: String, input: CategoryInput): AppResult<Category> {
        val existing = categoryDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (existing.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        val issues = validator.validate(input)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        val trimmedName = input.name.trim()
        if (categoryDao.countByName(existing.kind, trimmedName, excludeId = id) > 0) {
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
                colorArgb = input.colorArgb,
                iconColorArgb = input.iconColorArgb,
                iconKey = input.iconKey,
                updatedAt = now,
                syncPending = true
            )
            categoryDao.update(updated)
            updated.toDomain()
        }
    }

    override suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit> {
        val existing = categoryDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (existing.isArchived == archived) {
            return AppResult.Success(Unit)
        }

        if (existing.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        if (archived && categoryDao.countActiveByKind(existing.kind) <= 1) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.LAST_ACTIVE_CATEGORY))
        }

        return safeCall {
            val now = clock.millis()
            categoryDao.update(existing.copy(isArchived = archived, updatedAt = now, syncPending = true))
        }
    }

    override suspend fun getUsage(id: String): CategoryUsage {
        val usageRow = categoryDao.usageCounts(id)
        return CategoryUsage(
            transactionCount = usageRow.transactionCount,
            budgetCount = usageRow.budgetCount
        )
    }

    override suspend fun delete(id: String, reassignToId: String?): AppResult<Unit> {
        val category = categoryDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        if (category.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        if (!category.isArchived && categoryDao.countActiveByKind(category.kind) <= 1) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.LAST_ACTIVE_CATEGORY))
        }

        val usage = categoryDao.usageCounts(id)
        val hasUsage = usage.transactionCount > 0 || usage.budgetCount > 0

        if (hasUsage && reassignToId == null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_IN_USE))
        }

        val now = clock.millis()
        if (reassignToId != null) {
            if (reassignToId == id) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_IN_USE))
            }
            val target = categoryDao.getById(reassignToId)
                ?: return AppResult.Failure(AppError.NotFound)

            if (target.isArchived || target.kind != category.kind) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_IN_USE))
            }

            return safeCall {
                database.withTransaction {
                    val budgetIds = categoryDao.getBudgetIdsForCategory(id)
                    categoryDao.reassignTransactions(fromId = id, toId = reassignToId, updatedAt = now)
                    categoryDao.deleteBudgetsForCategory(id)
                    categoryDao.deleteById(id)
                    pendingDeletionDao.insert(PendingDeletionEntity("CATEGORY", id, now))
                    for (budgetId in budgetIds) {
                        pendingDeletionDao.insert(PendingDeletionEntity("BUDGET", budgetId, now))
                    }
                }
            }
        } else {
            return safeCall {
                database.withTransaction {
                    val budgetIds = categoryDao.getBudgetIdsForCategory(id)
                    categoryDao.deleteBudgetsForCategory(id)
                    categoryDao.deleteById(id)
                    pendingDeletionDao.insert(PendingDeletionEntity("CATEGORY", id, now))
                    for (budgetId in budgetIds) {
                        pendingDeletionDao.insert(PendingDeletionEntity("BUDGET", budgetId, now))
                    }
                }
            }
        }
    }
}
