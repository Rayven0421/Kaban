package com.aetherbyte.kaban.domain.model

import java.time.LocalDate

data class Budget(
    val id: String,
    val periodType: BudgetPeriodType,
    val categoryId: String? = null,
    val amountMinor: Long,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class BudgetInput(
    val periodType: BudgetPeriodType,
    val categoryId: String? = null,
    val amountMinor: Long? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null
)

data class BudgetProgress(
    val budget: Budget,
    val categoryName: String? = null,
    val categoryColorArgb: Int? = null,
    val categoryIconKey: String? = null,
    val categoryIconColorArgb: Int? = null,
    val periodRange: DateRange,
    val spentMinor: Long,
    val remainingMinor: Long,
    val fractionUsed: Double,
    val elapsedFraction: Double,
    val paceState: PaceState
)
