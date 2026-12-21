package com.example.nutritiontracker.domain.model

data class QuantifiedFoodNutrients(
    val carbs: Float,
    val protein: Float,
    val fat: Float,
    val fibre: Float?,
    val water: Float,
)


data class GroupedRecommendationFood(
    val breakfast: List<RecommendationFood>,
    val lunch: List<RecommendationFood>,
    val dinner: List<RecommendationFood>
) {
    operator fun get(mealType: MealType): List<RecommendationFood> {
        return when (mealType) {
            MealType.BREAKFAST -> this.breakfast
            MealType.LUNCH -> this.lunch
            MealType.DINNER -> this.dinner
            else -> throw IllegalArgumentException("MealType should not be unspecified")
        }
    }
}

data class RecommendationFood(
    val food: Food?,
    val mealType: MealType? = null,
//    val portion: Float,
//    val estimatedCalories: Float,
    val similarityScore: Float,
//    val nutrients: QuantifiedFoodNutrients?,
)
