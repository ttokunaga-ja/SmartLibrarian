package com.example.smartlibrarian.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * API response model for book recommendation data.
 * Represents a single book recommendation with relevance score and AI-generated reason.
 * Implements Parcelable for Navigation Component support.
 */
@Parcelize
data class BookRecommendation(
    val rank: Int,
    @SerializedName("book_id")
    val bookId: Int,
    val title: String,
    val author: String,
    val price: Int,
    val isbn: String,
    @SerializedName("matched_aspect")
    val matchedAspect: String,
    @SerializedName("relevance_score")
    val relevanceScore: Double,
    val reason: String
) : Parcelable {
    /**
     * Generates Amazon search URL based on ISBN.
     * Uses ISBN for flexible search across both paper and e-book formats.
     */
    fun getAmazonUrl(): String = "https://www.amazon.co.jp/s?k=$isbn"
}
