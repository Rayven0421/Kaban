package com.aetherbyte.kaban.domain.model

import java.time.LocalDate

data class SavingsGoal(
    val id: String,
    val name: String,
    val targetAmountMinor: Long,
    val targetDate: LocalDate? = null,
    val description: String? = null,
    val colorArgb: Int,
    val iconKey: String,
    val isArchived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val iconColorArgb: Int? = null
)

data class GoalInput(
    val name: String = "",
    val targetAmountMinor: Long? = null,
    val targetDate: LocalDate? = null,
    val description: String? = null,
    val colorArgb: Int,
    val iconKey: String,
    val iconColorArgb: Int? = null
)

data class GoalProgress(
    val goal: SavingsGoal,
    val savedMinor: Long,
    val remainingMinor: Long,
    val fraction: Double,
    val isComplete: Boolean,
    val suggestedMonthlyMinor: Long? = null
)
