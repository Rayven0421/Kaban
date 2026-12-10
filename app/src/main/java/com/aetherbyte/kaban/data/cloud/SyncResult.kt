package com.aetherbyte.kaban.data.cloud

data class SyncResult(
    val pushed: Int,
    val pulled: Int,
    val skipped: Int
)

enum class FirstSyncChoice {
    MERGE,
    REPLACE_LOCAL_WITH_CLOUD
}
