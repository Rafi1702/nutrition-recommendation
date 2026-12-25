package com.example.nutritiontracker.data.model.recommendation_foods

import com.example.nutritiontracker.data.model.food.FoodResponseDto
import com.google.gson.annotations.SerializedName


data class RecommendationFoodResponseDto(
    val breakfast: List<RecommendationFoodItemResponseDto>,
    val lunch: List<RecommendationFoodItemResponseDto>,
    val dinner: List<RecommendationFoodItemResponseDto>
)

data class RecommendationFoodItemResponseDto(
    @SerializedName("food")
    val food: FoodResponseDto?,

    @SerializedName("similarity_score")
    val similarityScore: Float,

    @SerializedName("meal_type")
    val mealType: String,

    @SerializedName("food_group")
    val foodGroup: String
)

data class QuantifiedFoodNutrientsDto(
    @SerializedName("carbs_g")
    val quantisedCarbs: Float,

    @SerializedName("protein_g")
    val quantisedProtein: Float,

    @SerializedName("fat_g")
    val quantisedFat: Float,

    @SerializedName("fibre_g")
    val quantisedFibre: Float?,

    @SerializedName("water_g")
    val quantisedWater: Float,
)


