package com.example.nutritiontracker.data.model.recommendation_foods

import com.example.nutritiontracker.data.model.food.toFood
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.QuantifiedFoodNutrients
import com.example.nutritiontracker.domain.model.RecommendationFood


fun RecommendationFoodResponseDto.toGroupedRecommendationFood(): GroupedRecommendationFood =
    GroupedRecommendationFood(
        breakfast = this.breakfast.toRecommendationFoods(),
        lunch = this.lunch.toRecommendationFoods(),
        dinner = this.dinner.toRecommendationFoods(),
    )


fun List<RecommendationFoodItemResponseDto>.toRecommendationFoods(): List<RecommendationFood> =
    this.map {
        it.toRecommendationFood()
    }

fun RecommendationFoodItemResponseDto.toRecommendationFood(): RecommendationFood =
    RecommendationFood(
        food = this.food?.toFood(),
        similarityScore = this.similarityScore,

//    nutrients = this.quantifiedFoodNutrientsDto?.toQuantifiedFoodNutrients(),
    )

fun QuantifiedFoodNutrientsDto.toQuantifiedFoodNutrients(): QuantifiedFoodNutrients =
    QuantifiedFoodNutrients(
        carbs = this.quantisedCarbs,
        protein = this.quantisedProtein,
        fat = this.quantisedFat,
        fibre = this.quantisedFibre,
        water = this.quantisedWater,
    )
