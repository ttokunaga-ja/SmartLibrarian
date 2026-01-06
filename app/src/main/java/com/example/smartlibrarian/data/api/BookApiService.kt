package com.example.smartlibrarian.data.api

import com.example.smartlibrarian.data.model.ApiResponse
import com.example.smartlibrarian.data.model.SearchRequest
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit API service for book recommendation endpoint.
 */
interface BookApiService {

    /**
     * Requests book recommendations for a given natural language query.
     *
     * @param request The search request containing user query.
     * @return API response with list of recommended books.
     */
    @POST("recommend")
    suspend fun getRecommendations(
        @Body request: SearchRequest
    ): ApiResponse
}
