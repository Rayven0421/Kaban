package com.aetherbyte.kaban.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "savings_goals",
    indices = [
        Index(value = ["is_archived"], name = "idx_goals_archived")
    ]
)
data class SavingsGoalEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    @ColumnInfo(name = "target_amount_minor")
    val targetAmountMinor: Long,
    @ColumnInfo(name = "target_date")
    val targetDate: LocalDate? = null,
    val description: String? = null,
    @ColumnInfo(name = "color_argb")
    val colorArgb: Int,
    @ColumnInfo(name = "icon_key")
    val iconKey: String,
    @ColumnInfo(name = "is_archived")
    val isArchived: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
