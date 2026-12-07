package com.aetherbyte.kaban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsGoalDao {

    @Query("SELECT * FROM savings_goals ORDER BY is_archived ASC, created_at ASC")
    fun observeAll(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    fun observeById(id: String): Flow<SavingsGoalEntity?>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    fun getById(id: String): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(entity: SavingsGoalEntity)

    @Update
    fun update(entity: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals WHERE id = :id")
    fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM savings_goals WHERE name = :name COLLATE NOCASE AND (:excludeId IS NULL OR id <> :excludeId)")
    fun countByName(name: String, excludeId: String? = null): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(list: List<SavingsGoalEntity>)

    @Query("DELETE FROM savings_goals")
    fun deleteAll()

    @Query("SELECT * FROM savings_goals")
    fun getAll(): List<SavingsGoalEntity>
}
