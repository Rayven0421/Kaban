package com.aetherbyte.kaban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aetherbyte.kaban.data.local.entity.PendingDeletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingDeletionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: PendingDeletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entities: List<PendingDeletionEntity>)

    @Query("SELECT * FROM pending_deletions")
    fun getAll(): List<PendingDeletionEntity>

    @Query("DELETE FROM pending_deletions WHERE entity_type = :type AND entity_id = :id")
    fun delete(type: String, id: String)

    @Query("SELECT COUNT(*) FROM pending_deletions")
    fun count(): Flow<Int>

    @Query("DELETE FROM pending_deletions")
    fun deleteAll()
}
