package com.aetherbyte.kaban.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(
    tableName = "pending_deletions",
    primaryKeys = ["entity_type", "entity_id"]
)
data class PendingDeletionEntity(
    @ColumnInfo(name = "entity_type")
    val entityType: String,
    @ColumnInfo(name = "entity_id")
    val entityId: String,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long
)
