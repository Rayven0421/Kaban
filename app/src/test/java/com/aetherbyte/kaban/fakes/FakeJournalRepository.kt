package com.aetherbyte.kaban.fakes

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.domain.model.JournalEntry
import com.aetherbyte.kaban.domain.model.JournalInput
import com.aetherbyte.kaban.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID

class FakeJournalRepository : JournalRepository {
    private val entries = MutableStateFlow<List<JournalEntry>>(emptyList())

    fun setEntries(list: List<JournalEntry>) {
        entries.value = list
    }

    override fun observeAll(query: String): Flow<List<JournalEntry>> {
        val trimmed = query.trim()
        return entries.map { list ->
            if (trimmed.isEmpty()) list
            else list.filter { it.title.contains(trimmed, ignoreCase = true) || it.body.contains(trimmed, ignoreCase = true) }
        }
    }

    override suspend fun getById(id: String): JournalEntry? {
        return entries.value.find { it.id == id }
    }

    override suspend fun add(input: JournalInput): AppResult<JournalEntry> {
        val now = Instant.now().toEpochMilli()
        val entry = JournalEntry(
            id = input.id ?: UUID.randomUUID().toString(),
            title = input.title,
            body = input.body,
            entryDate = input.entryDate,
            linkedGoalId = input.linkedGoalId,
            linkedTransactionId = input.linkedTransactionId,
            createdAt = now,
            updatedAt = now
        )
        entries.value = entries.value + entry
        return AppResult.Success(entry)
    }

    override suspend fun update(id: String, input: JournalInput): AppResult<JournalEntry> {
        val existing = entries.value.find { it.id == id }
            ?: return AppResult.Failure(AppError.NotFound)
        val updated = existing.copy(
            title = input.title,
            body = input.body,
            entryDate = input.entryDate,
            linkedGoalId = input.linkedGoalId,
            linkedTransactionId = input.linkedTransactionId,
            updatedAt = Instant.now().toEpochMilli()
        )
        entries.value = entries.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        val existing = entries.value.find { it.id == id }
            ?: return AppResult.Failure(AppError.NotFound)
        entries.value = entries.value.filter { it.id != id }
        return AppResult.Success(Unit)
    }
}
