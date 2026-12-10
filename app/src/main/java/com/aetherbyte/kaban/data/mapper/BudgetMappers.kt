package com.aetherbyte.kaban.data.mapper

import com.aetherbyte.kaban.data.local.entity.BudgetEntity
import com.aetherbyte.kaban.domain.model.Budget

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    periodType = periodType,
    categoryId = categoryId,
    amountMinor = amountMinor,
    startDate = startDate,
    endDate = endDate,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Budget.toEntity(syncPending: Boolean = true): BudgetEntity = BudgetEntity(
    id = id,
    periodType = periodType,
    categoryId = categoryId,
    amountMinor = amountMinor,
    startDate = startDate,
    endDate = endDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncPending = syncPending
)
