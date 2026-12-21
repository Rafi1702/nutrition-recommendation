package com.example.nutritiontracker.data.repository

import androidx.paging.PagingData
import com.example.nutritiontracker.data.model.recommendation_foods.toGroupedRecommendationFood
import com.example.nutritiontracker.data.remote.RecommendationFoodRemoteDataSource
import com.example.nutritiontracker.data.utils.safeCall
import com.example.nutritiontracker.domain.model.GroupedRecommendationFood
import com.example.nutritiontracker.domain.model.RecommendationFood
import com.example.nutritiontracker.domain.repository.FoodRecommendationRepository
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class FoodRecommendationRepositoryImpl @Inject constructor(
    private val recommendationFoodRemoteDataSource: RecommendationFoodRemoteDataSource,
) : FoodRecommendationRepository {

    override fun getRecommendedFoods() =
//        defaultPagerCreation(initialCursor = PageCursor.Page(0), ioCall = { cursor ->
//            recommendationFoodRemoteDataSource.getRecommendedFoods(
//                mapOf("cursor" to cursor, "limit" to ITEMS_LIMIT)
//            )
//        }, mapToData = { json -> json.toRecommendationFood() })
        emptyFlow<PagingData<RecommendationFood>>()

    override suspend fun getRecommendedFoodList(): Result<GroupedRecommendationFood> {
        val response = safeCall { recommendationFoodRemoteDataSource.getRecommendedFoodList() }

        return response.fold(
            onSuccess = { res ->
                Result.success(res.data.toGroupedRecommendationFood())
            },
            onFailure = { err ->
                Result.failure(err)
            }
        )
    }
}
