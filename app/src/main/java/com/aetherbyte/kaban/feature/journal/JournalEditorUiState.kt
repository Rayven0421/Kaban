package com.aetherbyte.kaban.feature.journal

import com.aetherbyte.kaban.core.common.ValidationIssue
import java.time.LocalDate

data class JournalEditorUiState(
    val entryId: String? = null,
    val title: String = "",
    val body: String = "",
    val entryDate: LocalDate = LocalDate.now(),
    val linkedGoalId: String? = null,
    val linkedTransactionId: String? = null,
    val issues: List<ValidationIssue> = emptyList(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)
