package com.aetherbyte.kaban.domain.model

enum class SyncState {
    SIGNED_OUT,
    UNAVAILABLE,
    IDLE,
    SYNCING,
    OFFLINE,
    ERROR
}

data class SyncStatus(
    val state: SyncState,
    val pendingCount: Int,
    val lastSyncedAtEpochMs: Long? = null,
    val errorMessage: String? = null
)

data class AccountInspection(
    val cloudCurrency: String?,
    val cloudHasData: Boolean,
    val localHasData: Boolean,
    val lastSyncedUid: String?
)
