package com.aetherbyte.kaban.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.data.local.projection.CategoryTotalRow
import com.aetherbyte.kaban.data.local.projection.DailyTotalRow
import com.aetherbyte.kaban.data.local.projection.GoalSavedRow
import com.aetherbyte.kaban.data.local.projection.HistorySummaryRow
import com.aetherbyte.kaban.data.local.projection.TransactionItemRow
import com.aetherbyte.kaban.data.local.projection.TypeTotalsRow
import com.aetherbyte.kaban.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(entity: TransactionEntity)

    @Update
    fun update(entity: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    fun deleteById(id: String)

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun getById(id: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun getByIdOrNull(id: String): TransactionEntity?

    @Query("SELECT id FROM transactions WHERE goal_id = :goalId")
    fun getTransactionIdsForGoal(goalId: String): List<String>

    @Query("""
        SELECT t.*, c.name AS categoryName, c.color_argb AS categoryColorArgb, c.icon_color_argb AS categoryIconColorArgb,
               c.icon_key AS categoryIconKey, g.name AS goalName
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.category_id
        LEFT JOIN savings_goals g ON g.id = t.goal_id
        ORDER BY t.occurred_on DESC, t.created_at DESC
        LIMIT :limit
    """)
    fun observeRecent(limit: Int): Flow<List<TransactionItemRow>>

    @Query("""
        SELECT
          COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount_minor END), 0) AS incomeMinor,
          COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount_minor END), 0) AS expenseMinor,
          COALESCE(SUM(CASE WHEN type = 'SAVINGS_DEPOSIT' THEN amount_minor END), 0) AS depositMinor,
          COALESCE(SUM(CASE WHEN type = 'SAVINGS_WITHDRAWAL' THEN amount_minor END), 0) AS withdrawalMinor
        FROM transactions
    """)
    fun observeBalanceTotals(): Flow<TypeTotalsRow>

    @Query("""
        SELECT
          COALESCE(SUM(CASE WHEN t.type = 'INCOME'
                AND (c.system_key IS NULL OR c.system_key <> 'OPENING_BALANCE')
                THEN t.amount_minor END), 0) AS incomeMinor,
          COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount_minor END), 0) AS expenseMinor,
          COALESCE(SUM(CASE WHEN t.type = 'SAVINGS_DEPOSIT' THEN t.amount_minor END), 0) AS depositMinor,
          COALESCE(SUM(CASE WHEN t.type = 'SAVINGS_WITHDRAWAL' THEN t.amount_minor END), 0) AS withdrawalMinor
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.category_id
        WHERE t.occurred_on BETWEEN :start AND :end
    """)
    fun observePeriodTotals(start: LocalDate, end: LocalDate): Flow<TypeTotalsRow>

    @Query("""
        SELECT occurred_on AS date, SUM(amount_minor) AS amountMinor
        FROM transactions
        WHERE type = 'EXPENSE' AND occurred_on BETWEEN :start AND :end
        GROUP BY occurred_on ORDER BY occurred_on
    """)
    fun observeDailyExpenseTotals(start: LocalDate, end: LocalDate): Flow<List<DailyTotalRow>>

    @Query("""
        SELECT c.id AS categoryId, c.name AS name, c.color_argb AS colorArgb, c.icon_key AS iconKey,
               SUM(t.amount_minor) AS amountMinor, COUNT(*) AS transactionCount
        FROM transactions t JOIN categories c ON c.id = t.category_id
        WHERE t.type = 'EXPENSE' AND t.occurred_on BETWEEN :start AND :end
        GROUP BY c.id ORDER BY amountMinor DESC
    """)
    fun observeExpenseByCategory(start: LocalDate, end: LocalDate): Flow<List<CategoryTotalRow>>

    @Query("""
        SELECT COALESCE(SUM(amount_minor), 0) FROM transactions
        WHERE type = 'EXPENSE' AND occurred_on BETWEEN :start AND :end
          AND (:categoryId IS NULL OR category_id = :categoryId)
    """)
    fun observeExpenseTotal(start: LocalDate, end: LocalDate, categoryId: String?): Flow<Long>

    @Query("""
        SELECT goal_id AS goalId,
               SUM(CASE WHEN type = 'SAVINGS_DEPOSIT' THEN amount_minor ELSE -amount_minor END) AS savedMinor
        FROM transactions WHERE goal_id IS NOT NULL GROUP BY goal_id
    """)
    fun observeSavedByGoal(): Flow<List<GoalSavedRow>>

    @Query("""
        SELECT COALESCE(SUM(CASE WHEN type = 'SAVINGS_DEPOSIT' THEN amount_minor ELSE -amount_minor END), 0)
        FROM transactions WHERE goal_id = :goalId
    """)
    fun savedForGoal(goalId: String): Long

    @Query("""
        SELECT t.*, c.name AS categoryName, c.color_argb AS categoryColorArgb, c.icon_color_argb AS categoryIconColorArgb,
               c.icon_key AS categoryIconKey, g.name AS goalName
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.category_id
        LEFT JOIN savings_goals g ON g.id = t.goal_id
        WHERE t.goal_id = :goalId
        ORDER BY t.occurred_on DESC, t.created_at DESC
    """)
    fun observeByGoal(goalId: String): Flow<List<TransactionItemRow>>

    @Query("""
        SELECT t.*, c.name AS categoryName, c.color_argb AS categoryColorArgb, c.icon_color_argb AS categoryIconColorArgb,
               c.icon_key AS categoryIconKey, g.name AS goalName
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.category_id
        LEFT JOIN savings_goals g ON g.id = t.goal_id
        WHERE t.occurred_on BETWEEN :start AND :end
        ORDER BY t.occurred_on DESC, t.created_at DESC
    """)
    fun getInRange(start: LocalDate, end: LocalDate): List<TransactionItemRow>

    @Query("""
        SELECT t.*, c.name AS categoryName, c.color_argb AS categoryColorArgb, c.icon_color_argb AS categoryIconColorArgb,
               c.icon_key AS categoryIconKey, g.name AS goalName
        FROM transactions t
        LEFT JOIN categories c ON c.id = t.category_id
        LEFT JOIN savings_goals g ON g.id = t.goal_id
        WHERE (:typesEmpty = 1 OR t.type IN (:types))
          AND (:categoriesEmpty = 1 OR t.category_id IN (:categoryIds))
          AND (:hasRange = 0 OR t.occurred_on BETWEEN :start AND :end)
          AND (:query = '' OR t.description LIKE '%' || :query || '%' ESCAPE '\\'
               OR t.note LIKE '%' || :query || '%' ESCAPE '\\')
          AND (:minAmount IS NULL OR t.amount_minor >= :minAmount)
          AND (:maxAmount IS NULL OR t.amount_minor <= :maxAmount)
        ORDER BY
          CASE WHEN :sort = 0 THEN t.occurred_on END DESC,
          CASE WHEN :sort = 1 THEN t.occurred_on END ASC,
          CASE WHEN :sort = 2 THEN t.amount_minor END DESC,
          CASE WHEN :sort = 3 THEN t.amount_minor END ASC,
          t.created_at DESC, t.id ASC
    """)
    fun pagingSource(
        typesEmpty: Int,
        types: java.util.List<TransactionType>,
        categoriesEmpty: Int,
        categoryIds: java.util.List<String>,
        hasRange: Int,
        start: LocalDate,
        end: LocalDate,
        query: String,
        minAmount: Long?,
        maxAmount: Long?,
        sort: Int
    ): PagingSource<Int, TransactionItemRow>

    @Query("""
        SELECT COUNT(*) AS count,
          COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount_minor END), 0) AS incomeMinor,
          COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount_minor END), 0) AS expenseMinor
        FROM transactions t
        WHERE (:typesEmpty = 1 OR t.type IN (:types))
          AND (:categoriesEmpty = 1 OR t.category_id IN (:categoryIds))
          AND (:hasRange = 0 OR t.occurred_on BETWEEN :start AND :end)
          AND (:query = '' OR t.description LIKE '%' || :query || '%' ESCAPE '\\'
               OR t.note LIKE '%' || :query || '%' ESCAPE '\\')
          AND (:minAmount IS NULL OR t.amount_minor >= :minAmount)
          AND (:maxAmount IS NULL OR t.amount_minor <= :maxAmount)
    """)
    fun observeHistorySummary(
        typesEmpty: Int,
        types: java.util.List<TransactionType>,
        categoriesEmpty: Int,
        categoryIds: java.util.List<String>,
        hasRange: Int,
        start: LocalDate,
        end: LocalDate,
        query: String,
        minAmount: Long?,
        maxAmount: Long?
    ): Flow<HistorySummaryRow>

    @Query("SELECT * FROM transactions")
    fun getAll(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    fun deleteAll()

    @Query("SELECT COUNT(*) > 0 FROM transactions")
    fun hasAny(): Boolean

    @Query("SELECT * FROM transactions WHERE sync_pending = 1")
    fun pendingRows(): List<TransactionEntity>

    @Query("UPDATE transactions SET sync_pending = 0 WHERE id = :id AND updated_at = :updatedAt")
    fun markSynced(id: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM transactions WHERE sync_pending = 1")
    fun pendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertFromRemote(entity: TransactionEntity)

    @Query("UPDATE transactions SET sync_pending = 1")
    fun markAllPending()
}
