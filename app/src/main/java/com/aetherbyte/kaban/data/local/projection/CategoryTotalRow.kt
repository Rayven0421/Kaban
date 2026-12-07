package com.aetherbyte.kaban.data.local.projection

data class CategoryTotalRow(
    val categoryId: String,
    val name: String,
    val colorArgb: Int,
    val iconKey: String,
    val amountMinor: Long,
    val transactionCount: Int
)
