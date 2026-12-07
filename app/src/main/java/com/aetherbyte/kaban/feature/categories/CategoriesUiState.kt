package com.aetherbyte.kaban.feature.categories

import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.CategoryUsage

sealed interface DeleteRequest {
    data class Simple(val category: Category) : DeleteRequest
    data class NeedsReassign(
        val category: Category,
        val usage: CategoryUsage,
        val targets: List<Category>
    ) : DeleteRequest
}

data class CategoriesUiState(
    val selectedKind: CategoryKind = CategoryKind.EXPENSE,
    val categories: List<Category> = emptyList(),
    val deleteRequest: DeleteRequest? = null
)
