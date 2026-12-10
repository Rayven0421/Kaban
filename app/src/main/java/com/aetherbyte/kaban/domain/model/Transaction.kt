package com.aetherbyte.kaban.domain.model

import java.time.LocalDate

data class Transaction(
    val id: String,
    val type: TransactionType,
    val amountMinor: Long,
    val occurredOn: LocalDate,
    val categoryId: String? = null,
    val goalId: String? = null,
    val description: String,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class TransactionItem(
    val transaction: Transaction,
    val categoryName: String? = null,
    val categoryColorArgb: Int? = null,
    val categoryIconKey: String? = null,
    val goalName: String? = null,
    val categoryIconColorArgb: Int? = null
)

data class TransactionInput(
    val type: TransactionType,
    val amountMinor: Long? = null,
    val date: LocalDate? = null,
    val categoryId: String? = null,
    val goalId: String? = null,
    val description: String = "",
    val note: String? = null,
    val id: String? = null
)
