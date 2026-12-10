package com.aetherbyte.kaban.feature.journal

import com.aetherbyte.kaban.domain.model.JournalEntry

data class JournalUiState(
    val query: String = "",
    val entries: List<JournalEntry> = emptyList()
)
