package com.example.nutritiontracker.ui.food.page

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutritiontracker.data.mocks.mockRecommendationFoods
import com.example.nutritiontracker.domain.model.FoodGroup
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.UserDailyNeeds
import com.example.nutritiontracker.domain.model.groupByFoodGroup
import com.example.nutritiontracker.ui.theme.NutritionTrackerTheme
import com.example.nutritiontracker.ui.utils.composable.QueryState
import kotlinx.coroutines.flow.MutableStateFlow

@Preview(showBackground = true)
@Composable
internal fun FoodRecommendationsPreview() {
    val fakeListFlow = MutableStateFlow<QueryState<GroupedRecommendationFood>>(
        QueryState.Success(
            GroupedRecommendationFood(
                breakfast = mockRecommendationFoods
                    .filter { it.foodGroup != FoodGroup.FRUIT }
                    .take(4)
                    .groupByFoodGroup(),
                lunch = mockRecommendationFoods.take(8).groupByFoodGroup(),
                dinner = mockRecommendationFoods.take(6).groupByFoodGroup(),
            ),
        ),
    )

    NutritionTrackerTheme {
        FoodRecommendationsContent(
            foodRecommendationListState = fakeListFlow,
            userDailyNeeds = UserDailyNeeds(
                breakfast = 550f,
                lunch = 750f,
                dinner = 650f,
            ),
        )
    }
}
