package com.aetherbyte.kaban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aetherbyte.kaban.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' ORDER BY entry_date DESC, created_at DESC")
    fun observeAll(query: String): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY entry_date DESC, created_at DESC")
    fun observeAll(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE id = :id")
    fun getById(id: String): JournalEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(entries: List<JournalEntryEntity>)

    @Update
    fun update(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    fun delete(id: String)

    @Query("DELETE FROM journal_entries")
    fun deleteAll()

    @Query("SELECT * FROM journal_entries")
    fun getAllList(): List<JournalEntryEntity>
}
