package com.aetherbyte.kaban.domain.model

data class AuthUser(
    val uid: String,
    val displayName: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val providerIds: List<String> = emptyList()
)
