package com.aetherbyte.kaban.domain.model

import java.time.LocalDate

data class JournalEntry(
    val id: String,
    val title: String,
    val body: String,
    val entryDate: LocalDate,
    val linkedGoalId: String?,
    val linkedTransactionId: String?,
    val createdAt: Long,
    val updatedAt: Long
)

data class JournalInput(
    val id: String? = null,
    val title: String,
    val body: String,
    val entryDate: LocalDate,
    val linkedGoalId: String? = null,
    val linkedTransactionId: String? = null
)
