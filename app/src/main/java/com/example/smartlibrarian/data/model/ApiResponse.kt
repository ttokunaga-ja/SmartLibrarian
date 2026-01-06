package com.example.smartlibrarian.data.model

/**
 * Wrapper for API response containing list of book recommendations.
 */
data class ApiResponse(
    val status: String,
    val recommendations: List<BookRecommendation>,
    val count: Int
)
