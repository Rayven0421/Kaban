package com.aetherbyte.kaban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.data.local.projection.CategoryUsageRow
import com.aetherbyte.kaban.domain.model.CategoryKind
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY kind, sort_order, name")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun getById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE id = :id")
    fun getByIdOrNull(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE system_key = :key")
    fun getBySystemKey(key: String): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(entity: CategoryEntity)

    @Update
    fun update(entity: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM categories WHERE kind = :kind AND name = :name COLLATE NOCASE AND (:excludeId IS NULL OR id <> :excludeId)")
    fun countByName(kind: CategoryKind, name: String, excludeId: String? = null): Int

    @Query("SELECT COUNT(*) FROM categories WHERE kind = :kind AND is_archived = 0")
    fun countActiveByKind(kind: CategoryKind): Int

    @Query("SELECT MAX(sort_order) FROM categories")
    fun maxSortOrder(): Int?

    @Query("SELECT (SELECT COUNT(*) FROM transactions WHERE category_id = :id) AS transactionCount, (SELECT COUNT(*) FROM budgets WHERE category_id = :id) AS budgetCount")
    fun usageCounts(id: String): CategoryUsageRow

    @Query("UPDATE transactions SET category_id = :toId, updated_at = :updatedAt, sync_pending = 1 WHERE category_id = :fromId")
    fun reassignTransactions(fromId: String, toId: String, updatedAt: Long)

    @Query("DELETE FROM budgets WHERE category_id = :id")
    fun deleteBudgetsForCategory(id: String)

    @Query("SELECT id FROM budgets WHERE category_id = :id")
    fun getBudgetIdsForCategory(id: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<CategoryEntity>)

    @Query("DELETE FROM categories")
    fun deleteAll()

    @Query("SELECT * FROM categories")
    fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE sync_pending = 1")
    fun pendingRows(): List<CategoryEntity>

    @Query("UPDATE categories SET sync_pending = 0 WHERE id = :id AND updated_at = :updatedAt")
    fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM categories WHERE sync_pending = 1")
    fun pendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertFromRemote(entity: CategoryEntity)

    @Query("UPDATE categories SET sync_pending = 1")
    fun markAllPending()
}
