package com.aetherbyte.kaban.data.mapper

import com.aetherbyte.kaban.data.local.entity.SavingsGoalEntity
import com.aetherbyte.kaban.domain.model.SavingsGoal

fun SavingsGoalEntity.toDomain(): SavingsGoal = SavingsGoal(
    id = id,
    name = name,
    targetAmountMinor = targetAmountMinor,
    targetDate = targetDate,
    description = description,
    colorArgb = colorArgb,
    iconColorArgb = iconColorArgb,
    iconKey = iconKey,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun SavingsGoal.toEntity(syncPending: Boolean = true): SavingsGoalEntity = SavingsGoalEntity(
    id = id,
    name = name,
    targetAmountMinor = targetAmountMinor,
    targetDate = targetDate,
    description = description,
    colorArgb = colorArgb,
    iconColorArgb = iconColorArgb,
    iconKey = iconKey,
    isArchived = isArchived,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncPending = syncPending
)
