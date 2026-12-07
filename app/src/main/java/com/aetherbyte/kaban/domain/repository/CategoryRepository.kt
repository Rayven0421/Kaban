package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryInput
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.CategoryUsage
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(includeArchived: Boolean = false): Flow<List<Category>>
    fun observeByKind(kind: CategoryKind, includeArchived: Boolean = false): Flow<List<Category>>
    suspend fun getById(id: String): Category?
    suspend fun add(input: CategoryInput): AppResult<Category>
    suspend fun update(id: String, input: CategoryInput): AppResult<Category>
    suspend fun setArchived(id: String, archived: Boolean): AppResult<Unit>
    suspend fun getUsage(id: String): CategoryUsage
    suspend fun delete(id: String, reassignToId: String? = null): AppResult<Unit>
}
