package com.aetherbyte.kaban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BudgetDao {

    @Query("""
        SELECT * FROM budgets
        WHERE start_date <= :monthEnd AND (end_date IS NULL OR end_date >= :monthStart)
        ORDER BY category_id IS NOT NULL, start_date DESC
    """)
    fun observeCovering(monthStart: LocalDate, monthEnd: LocalDate): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id")
    fun getById(id: String): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE id = :id")
    fun getByIdOrNull(id: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(entity: BudgetEntity)

    @Update
    fun update(entity: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    fun deleteById(id: String)

    @Query("""
        SELECT COUNT(*) FROM budgets
        WHERE period_type = 'MONTHLY'
          AND ((:categoryId IS NULL AND category_id IS NULL) OR (category_id = :categoryId))
          AND start_date <= COALESCE(:newEnd, '9999-12-31')
          AND (end_date IS NULL OR end_date >= :newStart)
          AND id <> :excludeId
    """)
    fun countMonthlyOverlap(
        categoryId: String?,
        newStart: LocalDate,
        newEnd: LocalDate?,
        excludeId: String
    ): Int

    @Query("SELECT * FROM budgets")
    fun getAll(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<BudgetEntity>)

    @Query("DELETE FROM budgets")
    fun deleteAll()

    @Query("SELECT * FROM budgets WHERE sync_pending = 1")
    fun pendingRows(): List<BudgetEntity>

    @Query("UPDATE budgets SET sync_pending = 0 WHERE id = :id AND updated_at = :updatedAt")
    fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM budgets WHERE sync_pending = 1")
    fun pendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertFromRemote(entity: BudgetEntity)

    @Query("UPDATE budgets SET sync_pending = 1")
    fun markAllPending()
}
