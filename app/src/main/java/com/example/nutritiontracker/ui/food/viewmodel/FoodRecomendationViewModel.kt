package com.example.nutritiontracker.ui.food.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.nutritiontracker.domain.model.RecommendationFood
import com.example.nutritiontracker.domain.usecase.foods.GetFoodRecommendationListUseCase
import com.example.nutritiontracker.domain.usecase.foods.GetFoodRecommendationUseCase
import com.example.nutritiontracker.ui.utils.composable.QueryState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.List


@HiltViewModel
class FoodRecommendationViewModel @Inject constructor(
    getFoodRecommendationUseCase: GetFoodRecommendationUseCase,
    private val getFoodRecommendationListUseCase: GetFoodRecommendationListUseCase
) :
    ViewModel() {
    val foodsRecommendation = getFoodRecommendationUseCase().cachedIn(viewModelScope)

    private val _uiState =
        MutableStateFlow<QueryState<List<RecommendationFood>>>(QueryState.Initial())

    val uiState = _uiState.asStateFlow()

    init {
        getFoodRecommendation()
    }

    fun getFoodRecommendation() {
        viewModelScope.launch {
            _uiState.update { QueryState.Initial() }

            getFoodRecommendationListUseCase().fold(onSuccess = { data ->
                _uiState.update { QueryState.Success(data) }
            }, onFailure = { err ->
                _uiState.update { QueryState.Error(err) }
            })
        }
    }
}