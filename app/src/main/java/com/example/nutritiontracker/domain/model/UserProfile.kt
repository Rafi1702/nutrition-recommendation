package com.example.nutritiontracker.domain.model


data class UserProfileData<out T>(
    val fromLocal: Boolean = false,
    val data: T?,
)

data class UserProfileWithAllergens(
    val userProfile: UserProfile,
    val allergens: List<Allergens> = emptyList(),
)
data class UserProfile(
    val gender: Gender,
    val dailyActivity: PersonalActivities,
    val birthDate: String = "",
    val age: Int = 0,
    val weight: Float,
    val height: Float,
    val needs: UserDailyNeeds = UserDailyNeeds(),
    val allergenIds: List<Int> = emptyList()
) {
    val nutritionNeeds: Int
        get() = 0
}

data class UserDailyNeeds(
    val breakfast: Float = 0f,
    val lunch: Float = 0f,
    val dinner: Float = 0f
) {
    operator fun get(mealType: MealType): Float = when (mealType) {
        MealType.BREAKFAST -> breakfast
        MealType.LUNCH -> lunch
        MealType.DINNER -> dinner
        MealType.UNSPECIFIED -> 0f
    }
}

fun createDefaultUserProfile(): UserProfile {
    return UserProfile(
        gender = Gender.MALE,
        dailyActivity = PersonalActivities.ACTIVE,
        birthDate = "",
        weight = 0f,
        height = 0f,
        age = 0,
        needs = UserDailyNeeds()
    )
}