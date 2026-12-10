package com.aetherbyte.kaban.data.cloud

data class CloudDoc(
    val id: String,
    val fields: Map<String, Any?>
)

sealed interface RemoteChange {
    data class Live(val id: String, val fields: Map<String, Any?>) : RemoteChange
    data class Tombstone(val id: String, val deletedAt: Long) : RemoteChange
}

data class CloudProfile(
    val currencyCode: String,
    val displayName: String? = null,
    val updatedAt: Long = 0L
)
