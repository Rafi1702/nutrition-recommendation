package com.example.nutritiontracker.data.remote

import com.example.nutritiontracker.data.model.recommendation_foods.RecommendationFoodResponseDto
import com.example.nutritiontracker.data.utils.PaginatedListResponse
import com.example.nutritiontracker.ui.utils.network.AuthorizationPolicy
import com.example.nutritiontracker.ui.utils.network.ContentType
import com.example.nutritiontracker.ui.utils.network.CustomHeader
import retrofit2.Response
import com.example.nutritiontracker.data.utils.Response as UtilResponse
import retrofit2.http.GET
import retrofit2.http.QueryMap

interface RecommendationFoodRemoteDataSource {
    @GET("/foods/recommendations")
    @CustomHeader(authPolicy = [AuthorizationPolicy.BEARER], contentType = ContentType.JSON)
    suspend fun getRecommendedFoods(@QueryMap(encoded = true) query: Map<String, Int?>): Response<PaginatedListResponse<RecommendationFoodResponseDto>>

    @GET("/foods/recommendations")
    @CustomHeader(authPolicy = [AuthorizationPolicy.BEARER], contentType = ContentType.JSON)
    suspend fun getRecommendedFoodList(): Response<UtilResponse<RecommendationFoodResponseDto>>
}
