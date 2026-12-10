package com.aetherbyte.kaban.data.local.projection

import androidx.room.Embedded
import com.aetherbyte.kaban.data.local.entity.TransactionEntity

data class TransactionItemRow(
    @Embedded val transaction: TransactionEntity,
    val categoryName: String?,
    val categoryColorArgb: Int?,
    val categoryIconColorArgb: Int? = null,
    val categoryIconKey: String?,
    val goalName: String?
)
