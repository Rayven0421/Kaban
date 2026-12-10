package com.aetherbyte.kaban.domain.model

data class Category(
    val id: String,
    val name: String,
    val kind: CategoryKind,
    val colorArgb: Int,
    val iconKey: String,
    val systemKey: String? = null,
    val isArchived: Boolean = false,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val iconColorArgb: Int? = null
)

data class CategoryInput(
    val name: String = "",
    val kind: CategoryKind,
    val colorArgb: Int,
    val iconKey: String,
    val iconColorArgb: Int? = null
)

data class CategoryUsage(
    val transactionCount: Int,
    val budgetCount: Int
)
