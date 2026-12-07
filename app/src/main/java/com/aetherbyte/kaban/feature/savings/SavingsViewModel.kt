package com.aetherbyte.kaban.feature.savings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.GoalProgress
import com.aetherbyte.kaban.domain.money.SupportedCurrencies
import com.aetherbyte.kaban.domain.repository.PreferencesRepository
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val savingsRepository: SavingsRepository,
    preferencesRepository: PreferencesRepository? = null
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val showArchived: StateFlow<Boolean> = savedStateHandle.getStateFlow(
        KEY_SHOW_ARCHIVED,
        false
    )

    private val preferencesFlow = preferencesRepository?.preferences
        ?.map { SupportedCurrencies.byCode(it.currencyCode) }
        ?: flowOf(SupportedCurrencies.default)

    val uiState: StateFlow<SavingsUiState> = combine(
        showArchived,
        preferencesFlow,
        retryTrigger
    ) { archived, currency, _ ->
        Pair(archived, currency)
    }
        .flatMapLatest { (archived, currency) ->
            savingsRepository.observeGoals(includeArchived = archived)
                .map<List<GoalProgress>, UiState<List<GoalProgress>>> { goals ->
                    UiState.Content(goals)
                }
                .catch { emit(UiState.Error(UiText.Resource(R.string.error_unknown))) }
                .onStart { emit(UiState.Loading) }
                .map { goalsState ->
                    SavingsUiState(
                        showArchived = archived,
                        currency = currency,
                        goals = goalsState
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SavingsUiState()
        )

    fun onToggleArchived() {
        savedStateHandle[KEY_SHOW_ARCHIVED] = !showArchived.value
    }

    fun retry() {
        retryTrigger.value += 1
    }

    companion object {
        private const val KEY_SHOW_ARCHIVED = "showArchived"
    }
}
