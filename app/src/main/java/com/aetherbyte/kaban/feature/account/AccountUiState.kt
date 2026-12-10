package com.aetherbyte.kaban.feature.account

import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.AuthUser
import com.aetherbyte.kaban.domain.model.SyncState
import com.aetherbyte.kaban.domain.model.SyncStatus

data class AccountUiState(
    val user: AuthUser? = null,
    val displayName: String = "",
    val isLoading: Boolean = false,
    val isInitializing: Boolean = true,
    val syncStatus: SyncStatus = SyncStatus(state = SyncState.SIGNED_OUT, pendingCount = 0),
    val showSignOutDialog: Boolean = false,
    val showEditNameDialog: Boolean = false,
    val editNameValue: String = "",
    val showDeleteAccountDialog: Boolean = false,
    val deleteAccountTypedText: String = "",
    val error: UiText? = null,
)
