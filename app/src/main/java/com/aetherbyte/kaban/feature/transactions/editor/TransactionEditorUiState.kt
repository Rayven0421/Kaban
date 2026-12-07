package com.aetherbyte.kaban.feature.transactions.editor

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.common.ValidationIssue
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.SavingsGoal
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.money.CurrencyInfo
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import java.time.LocalDate

data class TransactionFormState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountText: String = "",
    val categoryId: String? = null,
    val goalId: String? = null,
    val date: LocalDate = LocalDate.now(),
    val description: String = "",
    val note: String? = null,
    val issues: List<ValidationIssue> = emptyList(),
    val isSaving: Boolean = false,
    val generalError: UiText? = null
)

data class TransactionEditorUiState(
    val isLoading: Boolean = false,
    val isEditMode: Boolean = false,
    val notFound: Boolean = false,
    val form: TransactionFormState = TransactionFormState(),
    val categories: List<Category> = emptyList(),
    val goals: List<SavingsGoal> = emptyList(),
    val currency: CurrencyInfo = SupportedCurrencies.default,
    val savedInSelectedGoalMinor: Long = 0L,
    val addedCount: Int = 0,
    val hasUnsavedChanges: Boolean = false
)

sealed interface EditorEvent {
    data object Close : EditorEvent
}
