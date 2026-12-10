package com.aetherbyte.kaban.data.mapper

import com.aetherbyte.kaban.data.local.entity.CategoryEntity
import com.aetherbyte.kaban.domain.model.Category

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    kind = kind,
    colorArgb = colorArgb,
    iconColorArgb = iconColorArgb,
    iconKey = iconKey,
    systemKey = systemKey,
    isArchived = isArchived,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Category.toEntity(syncPending: Boolean = true): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    kind = kind,
    colorArgb = colorArgb,
    iconColorArgb = iconColorArgb,
    iconKey = iconKey,
    systemKey = systemKey,
    isArchived = isArchived,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncPending = syncPending
)
