package com.aetherbyte.kaban.data.local.projection

import java.time.LocalDate

data class DailyTotalRow(
    val date: LocalDate,
    val amountMinor: Long
)
