package com.example.nutritiontracker.domain.model

data class QuantifiedFoodNutrients(
    val carbs: Float,
    val protein: Float,
    val fat: Float,
    val fibre: Float?,
    val water: Float,
)


data class GroupedRecommendationFood(
    val breakfast: Map<FoodGroup, List<RecommendationFood>> = emptyFoodGroupMap(),
    val lunch: Map<FoodGroup, List<RecommendationFood>> = emptyFoodGroupMap(),
    val dinner: Map<FoodGroup, List<RecommendationFood>> = emptyFoodGroupMap(),
) {
    operator fun get(mealType: MealType): Map<FoodGroup, List<RecommendationFood>> {
        return when (mealType) {
            MealType.BREAKFAST -> this.breakfast
            MealType.LUNCH -> this.lunch
            MealType.DINNER -> this.dinner
            else -> throw IllegalArgumentException("MealType should not be unspecified")
        }
    }
}

fun emptyFoodGroupMap(): Map<FoodGroup, List<RecommendationFood>> =
    FoodGroup.entries.associateWith { emptyList() }

fun List<RecommendationFood>.groupByFoodGroup(): Map<FoodGroup, List<RecommendationFood>> {
    val grouped = this.groupBy { it.foodGroup }
    return FoodGroup.entries.associateWith { foodGroup -> grouped[foodGroup].orEmpty() }
}

data class RecommendationFood(
    val food: Food?,
    val mealType: MealType? = null,
    val foodGroup: FoodGroup,
//    val portion: Float,
//    val estimatedCalories: Float,
    val similarityScore: Float,
//    val nutrients: QuantifiedFoodNutrients?,
)
