package com.aetherbyte.kaban.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aetherbyte.kaban.domain.model.CategoryKind

@Entity(
    tableName = "categories",
    indices = [
        Index(value = ["kind", "name"], unique = true, name = "idx_categories_kind_name"),
        Index(value = ["system_key"], unique = true, name = "idx_categories_system_key"),
        Index(value = ["sync_pending"], name = "idx_categories_sync")
    ]
)
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "name", collate = ColumnInfo.NOCASE)
    val name: String,
    val kind: CategoryKind,
    @ColumnInfo(name = "color_argb")
    val colorArgb: Int,
    @ColumnInfo(name = "icon_color_argb")
    val iconColorArgb: Int? = null,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "system_key")
    val systemKey: String? = null,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "sync_pending")
    val syncPending: Boolean = true
)
