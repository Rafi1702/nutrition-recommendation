package com.example.nutritiontracker.domain.usecase.foods

import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.repository.FoodRecommendationRepository
import javax.inject.Inject

class GetFoodRecommendationListUseCase @Inject constructor(private val foodsRecommendationRepository: FoodRecommendationRepository) {
    suspend operator fun invoke(): Result<GroupedRecommendationFood> = foodsRecommendationRepository.getRecommendedFoodList()
}