package com.example.smartlibrarian.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity for saving favorite books locally.
 * Stores complete book information for offline viewing.
 */
@Entity(tableName = "saved_books")
data class SavedBookEntity(
    @PrimaryKey
    val bookId: Int,
    val title: String,
    val author: String,
    val price: Int,
    val isbn: String,
    val matchedAspect: String,
    val relevanceScore: Double,
    val reason: String,
    val savedAt: Long = System.currentTimeMillis()
)
