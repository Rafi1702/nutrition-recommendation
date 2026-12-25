package com.example.nutritiontracker.data.model.recommendation_foods

import com.example.nutritiontracker.data.model.food.toFood
import com.example.nutritiontracker.domain.model.FoodGroup
import com.example.nutritiontracker.domain.model.FoodGroupMap.toFoodGroup
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.QuantifiedFoodNutrients
import com.example.nutritiontracker.domain.model.RecommendationFood
import com.example.nutritiontracker.domain.model.groupByFoodGroup


fun RecommendationFoodResponseDto.toGroupedRecommendationFood(): GroupedRecommendationFood =
    GroupedRecommendationFood(
        breakfast = this.breakfast.toGroupedRecommendationFoodMap(),
        lunch = this.lunch.toGroupedRecommendationFoodMap(),
        dinner = this.dinner.toGroupedRecommendationFoodMap(),
    )

fun List<RecommendationFoodItemResponseDto>.toGroupedRecommendationFoodMap(): Map<FoodGroup, List<RecommendationFood>> =
    this.toRecommendationFoods().groupByFoodGroup()

fun List<RecommendationFoodItemResponseDto>.toRecommendationFoods(): List<RecommendationFood> =
    this.map {
        it.toRecommendationFood()
    }

fun RecommendationFoodItemResponseDto.toRecommendationFood(): RecommendationFood =
    RecommendationFood(
        food = this.food?.toFood(),
        foodGroup = this.foodGroup.toFoodGroup(),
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
