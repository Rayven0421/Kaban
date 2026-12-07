package com.aetherbyte.kaban.feature.savings.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.model.TransactionItem
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface GoalDetailEvent {
    object Close : GoalDetailEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GoalDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val savingsRepository: SavingsRepository,
    private val transactionRepository: TransactionRepository,
    private val snackbarController: SnackbarController,
    preferencesRepository: PreferencesRepository? = null,
) : ViewModel() {

    val goalId: String = checkNotNull(savedStateHandle.get<String>("goalId"))

    private val retryTrigger = MutableStateFlow(0)

    private val preferencesFlow = preferencesRepository?.preferences
        ?.map { SupportedCurrencies.byCode(it.currencyCode) }
        ?: flowOf(SupportedCurrencies.default)

    val uiState: StateFlow<GoalDetailUiState> = combine(
        preferencesFlow,
        retryTrigger
    ) { currency, _ -> currency }
        .flatMapLatest { currency ->
            combine(
                savingsRepository.observeGoal(goalId),
                transactionRepository.observeByGoal(goalId)
            ) { goalProgress: GoalProgress?, transactions: List<TransactionItem> ->
                if (goalProgress == null) {
                    GoalDetailUiState(
                        isLoading = false,
                        notFound = true,
                        currency = currency,
                    )
                } else {
                    GoalDetailUiState(
                        isLoading = false,
                        goalProgress = goalProgress,
                        transactions = transactions,
                        currency = currency,
                    )
                }
            }
        }
        .catch {
            emit(
                GoalDetailUiState(
                    isLoading = false,
                    generalError = UiText.Resource(R.string.error_unknown),
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GoalDetailUiState()
        )

    private val _eventChannel = Channel<GoalDetailEvent>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    fun onToggleArchive() {
        val currentGoal = uiState.value.goalProgress?.goal ?: return
        viewModelScope.launch {
            val newArchived = !currentGoal.isArchived
            val result = savingsRepository.setArchived(goalId, newArchived)
            if (result is AppResult.Success) {
                val messageRes = if (newArchived) R.string.goal_archived_snackbar else R.string.goal_unarchived_snackbar
                snackbarController.show(SnackbarMessage(UiText.Resource(messageRes)))
            }
        }
    }

    fun onDelete() {
        viewModelScope.launch {
            val result = savingsRepository.delete(goalId)
            if (result is AppResult.Success) {
                snackbarController.show(SnackbarMessage(UiText.Resource(R.string.goal_deleted_snackbar)))
                _eventChannel.send(GoalDetailEvent.Close)
            }
        }
    }

    fun retry() {
        retryTrigger.value += 1
    }
}
