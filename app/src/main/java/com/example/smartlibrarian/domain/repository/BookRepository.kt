package com.example.smartlibrarian.domain.repository

import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.data.db.SavedBookEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for book-related operations.
 * Defines contract for API calls and local database operations.
 */
interface BookRepository {

    /**
     * Fetches book recommendations for a given search query.
     *
     * @param query Natural language search query.
     * @return List of recommended books.
     * @throws Exception if API call fails.
     */
    suspend fun getRecommendations(query: String): List<BookRecommendation>

    /**
     * Saves a book as a favorite in local database.
     *
     * @param book The book recommendation to save.
     */
    suspend fun saveBook(book: BookRecommendation)

    /**
     * Removes a book from favorites.
     *
     * @param bookId The ID of the book to remove.
     */
    suspend fun removeBook(bookId: Int)

    /**
     * Retrieves all saved favorite books.
     *
     * @return Flow of list of saved books for reactive updates.
     */
    fun getFavoriteBooks(): Flow<List<SavedBookEntity>>

    /**
     * Checks if a specific book is saved as favorite.
     *
     * @param bookId The ID of the book to check.
     * @return true if the book is saved, false otherwise.
     */
    suspend fun isFavorite(bookId: Int): Boolean
}
