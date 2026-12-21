package com.example.nutritiontracker.ui.food.page

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.PagingData
import com.example.nutritiontracker.data.mocks.mockRecommendationFoods
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.utils.composable.QueryState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@SuppressLint("FlowOperatorInvokedInComposition")
@Preview(showBackground = true)
@Composable
internal fun FoodRecommendationsPreview() {
    val pagingData = PagingData.from(mockRecommendationFoods)
    val fakeDataFlow = MutableStateFlow(pagingData)

    val fakeListFlow = MutableStateFlow<QueryState<GroupedRecommendationFood>>(
        QueryState.Success(
            GroupedRecommendationFood(
                breakfast = mockRecommendationFoods,
                lunch = mockRecommendationFoods,
                dinner = mockRecommendationFoods
            )
        )
    )


    NutritionTrackerTheme {
        FoodRecommendationsContent(
            foodRecommendation = fakeDataFlow,
            foodRecommendationListState = fakeListFlow.asStateFlow()
        )
    }
}
