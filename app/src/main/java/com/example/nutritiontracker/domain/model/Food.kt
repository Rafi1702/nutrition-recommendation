package com.example.nutritiontracker.domain.model

import com.example.nutritiontracker.R
import kotlin.math.roundToInt


/*
    Label came from (string resource)
*/
enum class MacroType(val label: Int) {
    PROTEIN(R.string.macronutrients_protein),
    CARBS(R.string.macronutrients_carbs),
    FAT(R.string.macronutrients_fat),
}


enum class FoodSeverity {
    RECOMMEND,
    WARNING,
    NOT_RECOMMEND;
}

data class MacroNutrients(
    val type: MacroType,
    val serveValue: Double
)

/*
    The macros should be based on enum order
    to correctly calculate totalCalories
*/
data class Food(
    val id: Int,
    val name: String,
    val macros: List<MacroNutrients>
) {
    val totalCalories: Int
        get() = if (macros.isEmpty()) 0 else (macros[0].serveValue * 4 + macros[1].serveValue * 4 + macros[2].serveValue * 9).roundToInt()

    operator fun get(macroType: MacroType): MacroNutrients? {
        return try {
            when (macroType) {
                MacroType.PROTEIN -> macros[0]
                MacroType.CARBS -> macros[1]
                MacroType.FAT -> macros[2]
            }
        } catch (_: IndexOutOfBoundsException) {
            null
        }
    }
}
