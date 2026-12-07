package com.aetherbyte.kaban.feature.transactions

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppResult
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.SnackbarMessage
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.HistorySummary
import com.aetherbyte.kaban.domain.model.SortOrder
import com.aetherbyte.kaban.domain.model.TransactionFilter
import com.aetherbyte.kaban.domain.model.TransactionType
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import com.aetherbyte.kaban.navigation.Route
import com.aetherbyte.kaban.navigation.initialTypeOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    private val snackbarController: SnackbarController,
    private val clock: Clock
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val _rawFilterState = MutableStateFlow(getInitialFilterState())

    init {
        saveFilterStateToHandle(_rawFilterState.value)
    }

    private val debouncedQueryFlow: Flow<String> = _rawFilterState
        .map { it.query }
        .distinctUntilChanged()
        .debounce(350.milliseconds)
        .onStart { emit(_rawFilterState.value.query) }
        .distinctUntilChanged()

    private val nonQueryFilterFlow: Flow<HistoryFilterState> = _rawFilterState
        .map { it.copy(query = "") }
        .distinctUntilChanged()

    val appliedFilter: Flow<TransactionFilter> = combine(
        nonQueryFilterFlow,
        debouncedQueryFlow
    ) { nonQueryFilter, debouncedQuery ->
        nonQueryFilter.copy(query = debouncedQuery).toFilter()
    }.distinctUntilChanged()

    private val selectedIdFlow: StateFlow<String?> = savedStateHandle.getStateFlow(
        KEY_SELECTED_ID,
        null
    )

    private val summaryFlow: Flow<UiState<HistorySummary>> = combine(
        appliedFilter,
        retryTrigger
    ) { filter, _ -> filter }
        .flatMapLatest { filter ->
            transactionRepository.observeHistorySummary(filter)
                .map<HistorySummary, UiState<HistorySummary>> { summary ->
                    UiState.Content(summary)
                }
                .catch { emit(UiState.Error(UiText.Resource(R.string.error_unknown))) }
                .onStart { emit(UiState.Loading) }
        }

    val uiState: StateFlow<TransactionsUiState> = combine(
        _rawFilterState,
        summaryFlow,
        categoryRepository.observeAll(includeArchived = true),
        selectedIdFlow
    ) { filterState, summaryState, categories, selectedId ->
        val currentMonth = YearMonth.now(clock)
        val isFiltered = (filterState.types.isNotEmpty() ||
                filterState.categoryIds.isNotEmpty() ||
                filterState.query.isNotBlank() ||
                filterState.month != currentMonth ||
                filterState.sort != SortOrder.DATE_DESC)

        TransactionsUiState(
            filterState = filterState,
            summary = summaryState,
            categories = categories,
            selectedId = selectedId,
            isFiltered = isFiltered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionsUiState(
            filterState = _rawFilterState.value,
            summary = UiState.Loading,
            categories = emptyList(),
            selectedId = selectedIdFlow.value,
            isFiltered = false
        )
    )

    val items: Flow<PagingData<HistoryListItem>> = appliedFilter
        .flatMapLatest { filter ->
            val isDateSort = filter.sort == SortOrder.DATE_DESC || filter.sort == SortOrder.DATE_ASC
            transactionRepository.observeHistory(filter)
                .map { pagingData ->
                    pagingData
                        .map { item -> HistoryListItem.RowItem(item) as HistoryListItem }
                        .insertSeparators { before: HistoryListItem?, after: HistoryListItem? ->
                            if (!isDateSort) return@insertSeparators null
                            val afterRow = after as? HistoryListItem.RowItem ?: return@insertSeparators null
                            val beforeRow = before as? HistoryListItem.RowItem
                            if (beforeRow == null || beforeRow.item.transaction.occurredOn != afterRow.item.transaction.occurredOn) {
                                HistoryListItem.DayHeaderItem(afterRow.item.transaction.occurredOn)
                            } else {
                                null
                            }
                        }
                }
        }
        .cachedIn(viewModelScope)

    fun onQueryChange(query: String) {
        val updated = _rawFilterState.value.copy(query = query)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onTypeToggle(type: TransactionType) {
        val current = _rawFilterState.value.types
        val newTypes = if (type in current) current - type else current + type
        val updated = _rawFilterState.value.copy(types = newTypes)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onCategoryToggle(categoryId: String) {
        val current = _rawFilterState.value.categoryIds
        val newCategoryIds = if (categoryId in current) current - categoryId else current + categoryId
        val updated = _rawFilterState.value.copy(categoryIds = newCategoryIds)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onMonthChange(month: YearMonth) {
        val updated = _rawFilterState.value.copy(month = month)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onAllTimeToggle() {
        val currentMonth = _rawFilterState.value.month
        val newMonth = if (currentMonth != null) null else YearMonth.now(clock)
        val updated = _rawFilterState.value.copy(month = newMonth)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onSortChange(sort: SortOrder) {
        val updated = _rawFilterState.value.copy(sort = sort)
        _rawFilterState.value = updated
        saveFilterStateToHandle(updated)
    }

    fun onClearFilters() {
        val defaultFilter = HistoryFilterState(
            types = emptySet(),
            categoryIds = emptySet(),
            month = YearMonth.now(clock),
            query = "",
            sort = SortOrder.DATE_DESC
        )
        _rawFilterState.value = defaultFilter
        saveFilterStateToHandle(defaultFilter)
    }

    fun onSelect(id: String?) {
        savedStateHandle[KEY_SELECTED_ID] = id
    }

    fun onDelete(id: String) {
        viewModelScope.launch {
            when (val result = transactionRepository.delete(id)) {
                is AppResult.Success -> {
                    val deletedTx = result.value
                    snackbarController.show(
                        SnackbarMessage(
                            text = UiText.Resource(R.string.editor_deleted),
                            actionLabel = UiText.Resource(R.string.action_undo),
                            onAction = {
                                transactionRepository.restore(deletedTx)
                            }
                        )
                    )
                }
                is AppResult.Failure -> {
                    snackbarController.show(SnackbarMessage(UiText.Resource(R.string.error_unknown)))
                }
            }
        }
    }

    fun retrySummary() {
        retryTrigger.value += 1
    }

    private fun getInitialFilterState(): HistoryFilterState {
        val argsApplied = savedStateHandle.get<Boolean>(KEY_ARGS_APPLIED) == true
        if (argsApplied) {
            return getFilterStateFromHandle()
        }

        val routeParams = runCatching { savedStateHandle.toRoute<Route.Transactions>() }.getOrNull()
        val typeArg = routeParams?.initialTypeOrNull()
            ?: savedStateHandle.get<String>("initialType")?.let { name ->
                runCatching { TransactionType.valueOf(name) }.getOrNull()
            }
        val categoryIdArg = routeParams?.initialCategoryId
            ?: savedStateHandle.get<String>("initialCategoryId")
        val monthArg = (routeParams?.initialMonth ?: savedStateHandle.get<String>("initialMonth"))?.let { str ->
            runCatching { YearMonth.parse(str) }.getOrNull()
        }

        val initialFilter = HistoryFilterState(
            types = typeArg?.let { setOf(it) } ?: emptySet(),
            categoryIds = categoryIdArg?.let { setOf(it) } ?: emptySet(),
            month = monthArg ?: YearMonth.now(clock),
            query = "",
            sort = SortOrder.DATE_DESC
        )
        savedStateHandle[KEY_ARGS_APPLIED] = true
        return initialFilter
    }

    private fun getFilterStateFromHandle(): HistoryFilterState {
        val typesList = savedStateHandle.get<List<String>>(KEY_TYPES) ?: emptyList()
        val types = typesList.mapNotNull { name ->
            runCatching { TransactionType.valueOf(name) }.getOrNull()
        }.toSet()

        val categoryIds = (savedStateHandle.get<List<String>>(KEY_CATEGORY_IDS) ?: emptyList()).toSet()

        val monthStr = savedStateHandle.get<String?>(KEY_MONTH)
        val month = if (savedStateHandle.contains(KEY_MONTH)) {
            monthStr?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
        } else {
            YearMonth.now(clock)
        }

        val query = savedStateHandle.get<String>(KEY_QUERY) ?: ""

        val sortStr = savedStateHandle.get<String>(KEY_SORT)
        val sort = sortStr?.let { name -> runCatching { SortOrder.valueOf(name) }.getOrNull() }
            ?: SortOrder.DATE_DESC

        return HistoryFilterState(
            types = types,
            categoryIds = categoryIds,
            month = month,
            query = query,
            sort = sort
        )
    }

    private fun saveFilterStateToHandle(filterState: HistoryFilterState) {
        savedStateHandle[KEY_TYPES] = filterState.types.map { it.name }
        savedStateHandle[KEY_CATEGORY_IDS] = filterState.categoryIds.toList()
        savedStateHandle[KEY_MONTH] = filterState.month?.toString()
        savedStateHandle[KEY_QUERY] = filterState.query
        savedStateHandle[KEY_SORT] = filterState.sort.name
    }

    companion object {
        private const val KEY_TYPES = "filter_types"
        private const val KEY_CATEGORY_IDS = "filter_category_ids"
        private const val KEY_MONTH = "filter_month"
        private const val KEY_QUERY = "filter_query"
        private const val KEY_SORT = "filter_sort"
        private const val KEY_SELECTED_ID = "selected_id"
        private const val KEY_ARGS_APPLIED = "args_applied"
    }
}
