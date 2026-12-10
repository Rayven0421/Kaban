package com.aetherbyte.kaban.data.mapper

import com.aetherbyte.kaban.data.local.entity.TransactionEntity
import com.aetherbyte.kaban.data.local.projection.CategoryTotalRow
import com.aetherbyte.kaban.data.local.projection.DailyTotalRow
import com.aetherbyte.kaban.data.local.projection.HistorySummaryRow
import com.aetherbyte.kaban.data.local.projection.TransactionItemRow
import com.aetherbyte.kaban.data.local.projection.TypeTotalsRow
import com.aetherbyte.kaban.domain.model.CategoryTotal
import com.aetherbyte.kaban.domain.model.DailyTotal
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.Transaction
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.model.TypeTotals

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    type = type,
    amountMinor = amountMinor,
    occurredOn = occurredOn,
    categoryId = categoryId,
    goalId = goalId,
    description = description,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Transaction.toEntity(syncPending: Boolean = true): TransactionEntity = TransactionEntity(
    id = id,
    type = type,
    amountMinor = amountMinor,
    occurredOn = occurredOn,
    categoryId = categoryId,
    goalId = goalId,
    description = description,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncPending = syncPending
)

fun TransactionItemRow.toDomain(): TransactionItem = TransactionItem(
    transaction = transaction.toDomain(),
    categoryName = categoryName,
    categoryColorArgb = categoryColorArgb,
    categoryIconKey = categoryIconKey,
    goalName = goalName,
    categoryIconColorArgb = categoryIconColorArgb
)

fun TypeTotalsRow.toDomain(): TypeTotals = TypeTotals(
    incomeMinor = incomeMinor,
    expenseMinor = expenseMinor,
    depositMinor = depositMinor,
    withdrawalMinor = withdrawalMinor
)

fun DailyTotalRow.toDomain(): DailyTotal = DailyTotal(
    date = date,
    amountMinor = amountMinor
)

fun CategoryTotalRow.toDomain(): CategoryTotal = CategoryTotal(
    categoryId = categoryId,
    name = name,
    colorArgb = colorArgb,
    iconKey = iconKey,
    amountMinor = amountMinor,
    transactionCount = transactionCount
)

fun HistorySummaryRow.toDomain(): HistorySummary = HistorySummary(
    count = count,
    incomeMinor = incomeMinor,
    expenseMinor = expenseMinor
)
