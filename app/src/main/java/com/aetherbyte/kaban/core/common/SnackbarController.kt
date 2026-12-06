package com.aetherbyte.kaban.core.common

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SnackbarMessage(
    val text: UiText,
    val actionLabel: UiText? = null,
    val onAction: (suspend () -> Unit)? = null
)

@Singleton
class SnackbarController @Inject constructor() {
    private val channel = Channel<SnackbarMessage>(capacity = Channel.BUFFERED)
    val messages: Flow<SnackbarMessage> = channel.receiveAsFlow()

    suspend fun show(message: SnackbarMessage) {
        channel.send(message)
    }

    fun showBlocking(message: SnackbarMessage) {
        channel.trySend(message)
    }
}
