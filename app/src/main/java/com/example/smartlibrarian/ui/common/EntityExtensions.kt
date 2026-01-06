package com.example.smartlibrarian.ui.common

import com.example.smartlibrarian.data.db.SavedBookEntity
import com.example.smartlibrarian.data.model.BookRecommendation

/**
 * Extension function to convert SavedBookEntity to BookRecommendation.
 * Used for displaying favorite books in the BookAdapter.
 */
fun SavedBookEntity.toBookRecommendation(): BookRecommendation {
    return BookRecommendation(
        rank = 0,  // Default rank for saved books
        bookId = this.bookId,
        title = this.title,
        author = this.author,
        price = this.price,
        isbn = this.isbn,
        matchedAspect = this.matchedAspect,
        relevanceScore = this.relevanceScore,
        reason = this.reason
    )
}
