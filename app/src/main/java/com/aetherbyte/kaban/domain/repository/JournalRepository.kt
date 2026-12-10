package com.aetherbyte.kaban.domain.repository

import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.JournalEntry
import com.aetherbyte.kaban.domain.model.JournalInput
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun observeAll(query: String = ""): Flow<List<JournalEntry>>
    suspend fun getById(id: String): JournalEntry?
    suspend fun add(input: JournalInput): AppResult<JournalEntry>
    suspend fun update(id: String, input: JournalInput): AppResult<JournalEntry>
    suspend fun delete(id: String): AppResult<Unit>
}
