package com.aetherbyte.kaban.data.mapper

import com.aetherbyte.kaban.data.local.entity.JournalEntryEntity
import com.aetherbyte.kaban.domain.model.JournalEntry
import java.time.LocalDate

fun JournalEntryEntity.toDomain(): JournalEntry = JournalEntry(
    id = id,
    title = title,
    body = body,
    entryDate = LocalDate.parse(entryDate),
    linkedGoalId = linkedGoalId,
    linkedTransactionId = linkedTransactionId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun JournalEntry.toEntity(): JournalEntryEntity = JournalEntryEntity(
    id = id,
    title = title,
    body = body,
    entryDate = entryDate.toString(),
    linkedGoalId = linkedGoalId,
    linkedTransactionId = linkedTransactionId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
