package com.aetherbyte.kaban.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupDocument(
    val backupSchemaVersion: Int = 1,
    val appVersionName: String,
    val createdAtEpochMs: Long,
    val currencyCode: String,
    val categories: List<BackupCategory> = emptyList(),
    val transactions: List<BackupTransaction> = emptyList(),
    val budgets: List<BackupBudget> = emptyList(),
    val savingsGoals: List<BackupSavingsGoal> = emptyList(),
    val journalEntries: List<BackupJournalEntry> = emptyList()
)

@Serializable
data class BackupCategory(
    val id: String,
    val name: String,
    val kind: String,
    val colorArgb: Int,
    val iconKey: String,
    val systemKey: String? = null,
    val isArchived: Boolean,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupTransaction(
    val id: String,
    val type: String,
    val amountMinor: Long,
    val occurredOn: String,
    val categoryId: String? = null,
    val goalId: String? = null,
    val description: String? = null,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupBudget(
    val id: String,
    val periodType: String,
    val categoryId: String? = null,
    val amountMinor: Long,
    val startDate: String,
    val endDate: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupSavingsGoal(
    val id: String,
    val name: String,
    val targetAmountMinor: Long? = null,
    val targetDate: String? = null,
    val description: String? = null,
    val colorArgb: Int,
    val iconColorArgb: Int? = null,
    val iconKey: String,
    val isArchived: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupJournalEntry(
    val id: String,
    val title: String,
    val body: String,
    val entryDate: String,
    val linkedGoalId: String? = null,
    val linkedTransactionId: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
