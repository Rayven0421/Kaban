package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.CategoryUsage
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeCategoryRepository(
    initialCategories: List<Category> = emptyList()
) : CategoryRepository {

    val categoriesState = MutableStateFlow(initialCategories)
    var failNext: AppError? = null

    private fun checkFailNext(): AppResult.Failure? {
        val error = failNext
        if (error != null) {
            failNext = null
            return AppResult.Failure(error)
        }
        return null
    }

    override fun observeAll(includeArchived: Boolean): Flow<List<Category>> {
        return categoriesState.map { list ->
            list.filter { includeArchived || !it.isArchived }
        }
    }

    override fun observeByKind(kind: CategoryKind, includeArchived: Boolean): Flow<List<Category>> {
        return categoriesState.map { list ->
            list.filter { it.kind == kind && (includeArchived || !it.isArchived) }
        }
    }

    override suspend fun getById(id: String): Category? {
        return categoriesState.value.firstOrNull { it.id == id }
    }

    override suspend fun add(input: CategoryInput): AppResult<Category> {
        checkFailNext()?.let { return it }

        val trimmedName = input.name.trim()
        if (categoriesState.value.any { it.kind == input.kind && it.name.equals(trimmedName, ignoreCase = true) }) {
            return AppResult.Failure(
                AppError.Validation(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE)))
            )
        }

        val newCat = Category(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            kind = input.kind,
            colorArgb = input.colorArgb,
            iconKey = input.iconKey,
            systemKey = null,
            isArchived = false,
            sortOrder = categoriesState.value.size,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            iconColorArgb = input.iconColorArgb
        )
        categoriesState.value = categoriesState.value + newCat
        return AppResult.Success(newCat)
    }

    override suspend fun update(id: String, input: CategoryInput): AppResult<Category> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        if (existing.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        val trimmedName = input.name.trim()
        if (categoriesState.value.any { it.id != id && it.kind == existing.kind && it.name.equals(trimmedName, ignoreCase = true) }) {
            return AppResult.Failure(
                AppError.Validation(listOf(ValidationIssue(ValidationField.NAME, ValidationError.NAME_DUPLICATE)))
            )
        }

        val updated = existing.copy(
            name = trimmedName,
            colorArgb = input.colorArgb,
            iconKey = input.iconKey,
            iconColorArgb = input.iconColorArgb,
            updatedAt = System.currentTimeMillis()
        )
        categoriesState.value = categoriesState.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }

    override suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        if (existing.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        if (archived) {
            val activeInKind = categoriesState.value.count { it.kind == existing.kind && !it.isArchived }
            if (activeInKind <= 1) {
                return AppResult.Failure(AppError.Conflict(ConflictReason.LAST_ACTIVE_CATEGORY))
            }
        }

        val updated = existing.copy(isArchived = archived, updatedAt = System.currentTimeMillis())
        categoriesState.value = categoriesState.value.map { if (it.id == id) updated else it }
        return AppResult.Success(Unit)
    }

    var usageMap = mutableMapOf<String, CategoryUsage>()

    override suspend fun getUsage(id: String): CategoryUsage {
        return usageMap[id] ?: CategoryUsage(transactionCount = 0, budgetCount = 0)
    }

    override suspend fun delete(id: String, reassignToId: String?): AppResult<Unit> {
        checkFailNext()?.let { return it }

        val existing = getById(id) ?: return AppResult.Failure(AppError.NotFound)
        if (existing.systemKey != null) {
            return AppResult.Failure(AppError.Conflict(ConflictReason.CATEGORY_PROTECTED))
        }

        categoriesState.value = categoriesState.value.filter { it.id != id }
        return AppResult.Success(Unit)
    }
}
