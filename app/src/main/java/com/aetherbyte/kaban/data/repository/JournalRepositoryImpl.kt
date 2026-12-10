package com.aetherbyte.kaban.data.repository

import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.safeCall
import com.aetherbyte.kaban.data.local.dao.JournalDao
import com.aetherbyte.kaban.data.local.entity.JournalEntryEntity
import com.aetherbyte.kaban.data.mapper.toDomain
import com.aetherbyte.kaban.domain.model.JournalEntry
import com.aetherbyte.kaban.domain.model.JournalInput
import com.aetherbyte.kaban.domain.repository.JournalRepository
import com.aetherbyte.kaban.domain.validation.JournalValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.util.UUID
import javax.inject.Inject

class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao,
    private val validator: JournalValidator,
    private val clock: Clock
) : JournalRepository {

    override fun observeAll(query: String): Flow<List<JournalEntry>> {
        val trimmed = query.trim()
        val flow = if (trimmed.isEmpty()) {
            journalDao.observeAll()
        } else {
            journalDao.observeAll(trimmed)
        }
        return flow.map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getById(id: String): JournalEntry? {
        return journalDao.getById(id)?.toDomain()
    }

    override suspend fun add(input: JournalInput): AppResult<JournalEntry> {
        val issues = validator.validate(input)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        return safeCall {
            val now = clock.millis()
            val entity = JournalEntryEntity(
                id = input.id ?: UUID.randomUUID().toString(),
                title = input.title.trim(),
                body = input.body.trim(),
                entryDate = input.entryDate.toString(),
                linkedGoalId = input.linkedGoalId,
                linkedTransactionId = input.linkedTransactionId,
                createdAt = now,
                updatedAt = now
            )
            journalDao.insert(entity)
            entity.toDomain()
        }
    }

    override suspend fun update(id: String, input: JournalInput): AppResult<JournalEntry> {
        val existing = journalDao.getById(id)
            ?: return AppResult.Failure(AppError.NotFound)

        val issues = validator.validate(input)
        if (issues.isNotEmpty()) {
            return AppResult.Failure(AppError.Validation(issues))
        }

        return safeCall {
            val now = clock.millis()
            val updated = existing.copy(
                title = input.title.trim(),
                body = input.body.trim(),
                entryDate = input.entryDate.toString(),
                linkedGoalId = input.linkedGoalId,
                linkedTransactionId = input.linkedTransactionId,
                updatedAt = now
            )
            journalDao.update(updated)
            updated.toDomain()
        }
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        if (journalDao.getById(id) == null) {
            return AppResult.Failure(AppError.NotFound)
        }
        return safeCall {
            journalDao.delete(id)
        }
    }
}
