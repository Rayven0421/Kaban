package com.aetherbyte.kaban.navigation

import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.domain.model.TransactionType
import kotlinx.serialization.Serializable

sealed interface Route {

    @Serializable
    data object Dashboard : Route

    @Serializable
    data class Transactions(
        val initialType: String? = null,
        val initialCategoryId: String? = null,
        val initialMonth: String? = null
    ) : Route

    @Serializable
    data class TransactionEditor(
        val transactionId: String? = null,
        val type: String? = null,
        val goalId: String? = null
    ) : Route

    @Serializable
    data object Budgets : Route

    @Serializable
    data class BudgetEditor(
        val budgetId: String? = null,
        val month: String
    ) : Route

    @Serializable
    data object Savings : Route

    @Serializable
    data class GoalDetail(
        val goalId: String
    ) : Route

    @Serializable
    data class GoalEditor(
        val goalId: String? = null
    ) : Route

    @Serializable
    data object More : Route

    @Serializable
    data object Reports : Route

    @Serializable
    data object Categories : Route

    @Serializable
    data class CategoryEditor(
        val categoryId: String? = null,
        val kind: String? = null
    ) : Route

    @Serializable
    data object BackupRestore : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object About : Route

    @Serializable
    data object Account : Route

    @Serializable
    data object Journal : Route

    @Serializable
    data class JournalEditor(
        val entryId: String? = null
    ) : Route

    @Serializable
    data class EmailAuth(
        val mode: String? = null
    ) : Route
}

fun Route.Transactions.initialTypeOrNull(): TransactionType? =
    initialType?.let { text -> TransactionType.entries.firstOrNull { it.name == text } }

fun Route.TransactionEditor.typeOrNull(): TransactionType? =
    type?.let { text -> TransactionType.entries.firstOrNull { it.name == text } }

fun Route.CategoryEditor.kindOrNull(): CategoryKind? =
    kind?.let { text -> CategoryKind.entries.firstOrNull { it.name == text } }
