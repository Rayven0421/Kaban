package com.aetherbyte.kaban.core.common

import androidx.annotation.StringRes

sealed interface UiText {
    data class Resource(
        @StringRes val id: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    data class Plain(val text: String) : UiText
}
