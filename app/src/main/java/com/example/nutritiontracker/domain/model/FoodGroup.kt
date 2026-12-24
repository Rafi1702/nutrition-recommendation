package com.example.nutritiontracker.domain.model

enum class FoodGroup(val percentage: Float){
    VEGGIE(.2f),
    FRUIT(.2f),
    MAIN_DISH(.3f),
    SIDE_DISH(.3f);

    companion object{
         val foodGroupMap: Map<FoodGroup, List<String>> = mapOf(
             VEGGIE to listOf("Sayuran"),
             FRUIT to listOf("Buah"),
             MAIN_DISH to listOf("Serealia", "Umbi Berpati"),
             SIDE_DISH to listOf("Daging", "Ikan/Kerang/Udang dll","Telur")
         )
    }
}

object FoodGroupMap {
    fun String.toFoodGroup(): FoodGroup {
        return when (this) {
            "Sayuran" -> FoodGroup.VEGGIE
            "Buah" -> FoodGroup.FRUIT
            "Serealia", "Umbi Berpati" -> FoodGroup.MAIN_DISH
            "Daging", "Ikan/Kerang/Udang dll", "Telur" -> FoodGroup.SIDE_DISH
            else -> throw IllegalArgumentException("Invalid Food Group: $this")
        }
    }
}
