package com.example.nutritiontracker.ui.consumelog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.example.nutritiontracker.domain.model.MealType
import com.example.nutritiontracker.domain.usecase.consumelog.DeletePersonalConsumeLogUseCase
import com.example.nutritiontracker.domain.usecase.consumelog.GetPersonalGroupedConsumeLogUseCase
import com.example.nutritiontracker.ui.consumelog.model.ConsumeLogUiState
import com.example.nutritiontracker.ui.utils.DateRange
import com.example.nutritiontracker.ui.utils.composable.MutationState
import com.example.nutritiontracker.ui.utils.currentLocalDate
import com.example.nutritiontracker.ui.utils.formatWith
import com.example.nutritiontracker.ui.utils.minusDays
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.ExperimentalTime


//THIS list element based on day purpose to display and operate
// the local date
internal val TimeRangeFilterInDays = listOf(30, 15)

data class PersonalConsumeLogsFilter(
    val selectedTimeFilterValues: Int = TimeRangeFilterInDays.first(),
    val selectedMealTypes: List<MealType> = listOf(MealType.UNSPECIFIED)
) {
    @OptIn(ExperimentalTime::class)
    val dateRange: DateRange
        get() = DateRange(
            currentLocalDate().minusDays(this.selectedTimeFilterValues).formatWith(),
            currentLocalDate().formatWith(),
        )
}

@HiltViewModel
class ConsumeLogDetailViewModel @Inject constructor(
    private val getPersonalConsumeLogFlowUseCase: GetPersonalGroupedConsumeLogUseCase,
    private val deletePersonalConsumeLogUseCase: DeletePersonalConsumeLogUseCase,
) : ViewModel() {

    private val _personalConsumeLogFilterState = MutableStateFlow(PersonalConsumeLogsFilter())

    private val _singleMutations = MutableStateFlow<MutationState<Unit>>(MutationState.Idle)
    private val _bulkMutations = MutableStateFlow<MutationState<Unit>>(MutationState.Idle)

    val personalConsumeLogsFilter = _personalConsumeLogFilterState.asStateFlow()

    private val _eventMutation = Channel<MutationState<*>>(Channel.CONFLATED)
    val eventMutation = _eventMutation.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
    val consumeLogsFlow = _personalConsumeLogFilterState
        .flatMapLatest { filter ->
            getPersonalConsumeLogFlowUseCase(
                mealType = filter.selectedMealTypes.first(),
                startDate = filter.dateRange.startDate,
                endDate = filter.dateRange.endDate,
                groupBy = "consumed_at"
            ).map { pagingData ->
                pagingData.map { groupedConsumeLog ->
                    ConsumeLogUiState(groupedConsumeLog = groupedConsumeLog)
                }
            }
        }
        .cachedIn(viewModelScope)

    fun onSelectedMealTypesChange(
        mealTypes: List<MealType>
    ) {
        _personalConsumeLogFilterState.update { it.copy(selectedMealTypes = mealTypes) }
    }

    fun onSelectedTimeFilterValues(timeRange: Int) {
        _personalConsumeLogFilterState.update { it.copy(selectedTimeFilterValues = timeRange) }
    }

    fun deletePersonalConsumeLog(ids: List<Int>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            deletePersonalConsumeLogUseCase(consumeIds = ids).fold(
                onSuccess = { data ->
                    _bulkMutations.update { MutationState.Success(data) }
                    _eventMutation.send(MutationState.Success(Unit))
                },
                onFailure = { err ->
                    _bulkMutations.update { MutationState.Error(err) }
                    _eventMutation.send(MutationState.Error(err))
                }
            )

            _bulkMutations.update { MutationState.Idle }
        }
    }

    fun deletePersonalConsumeLog(id: Int) {
        _singleMutations.update { MutationState.Pending }

        viewModelScope.launch {
            delay(300)

            deletePersonalConsumeLogUseCase(consumeId = id).fold(
                onSuccess = { data ->
                    _singleMutations.update { MutationState.Success(data) }
                    _eventMutation.send(MutationState.Success(Unit))
                },
                onFailure = { err ->
                    _singleMutations.update { MutationState.Error(err) }
                    _eventMutation.send(MutationState.Error(err))
                }
            )

            _singleMutations.update { MutationState.Idle }
        }
    }
}