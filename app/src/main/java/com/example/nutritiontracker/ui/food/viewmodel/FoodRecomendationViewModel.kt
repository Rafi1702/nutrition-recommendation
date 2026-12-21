package com.example.nutritiontracker.ui.food.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.usecase.foods.GetFoodRecommendationListUseCase
import com.example.nutritiontracker.domain.usecase.foods.GetFoodRecommendationUseCase
import com.example.nutritiontracker.ui.utils.composable.QueryState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class FoodRecommendationViewModel @Inject constructor(
    getFoodRecommendationUseCase: GetFoodRecommendationUseCase,
    private val getFoodRecommendationListUseCase: GetFoodRecommendationListUseCase
) :
    ViewModel() {
    val foodsRecommendation = getFoodRecommendationUseCase().cachedIn(viewModelScope)

    private val _uiState =
        MutableStateFlow<QueryState<GroupedRecommendationFood>>(QueryState.Initial())

    val uiState = _uiState.asStateFlow()

    init {
        getFoodRecommendation()
    }

    fun getFoodRecommendation() {
        viewModelScope.launch {
            _uiState.value = QueryState.Initial()

            getFoodRecommendationListUseCase().fold(
                onSuccess = { data ->
                    _uiState.value = QueryState.Success(data)
                },
                onFailure = { err ->
                    _uiState.value = QueryState.Error(err)
                }
            )
        }
    }
}