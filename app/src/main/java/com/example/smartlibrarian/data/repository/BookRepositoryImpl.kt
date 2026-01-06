package com.example.smartlibrarian.data.repository

import com.example.smartlibrarian.data.api.BookApiService
import com.example.smartlibrarian.data.db.SavedBookDao
import com.example.smartlibrarian.data.db.SavedBookEntity
import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.data.model.SearchRequest
import com.example.smartlibrarian.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import timber.log.Timber
import javax.inject.Inject

/**
 * Implementation of BookRepository.
 * Handles API calls for book recommendations and local database operations for favorites.
 */
class BookRepositoryImpl @Inject constructor(
    private val apiService: BookApiService,
    private val savedBookDao: SavedBookDao
) : BookRepository {

    override suspend fun getRecommendations(query: String): List<BookRecommendation> {
        return try {
            val request = SearchRequest(query = query)
            val response = apiService.getRecommendations(request)
            Timber.d("API Response: ${response.count} recommendations received")
            response.recommendations
        } catch (e: Exception) {
            Timber.e(e, "Error fetching recommendations for query: $query")
            throw e
        }
    }

    override suspend fun saveBook(book: BookRecommendation) {
        return try {
            val entity = book.toEntity()
            savedBookDao.insert(entity)
            Timber.d("Book saved: ${book.title}")
        } catch (e: Exception) {
            Timber.e(e, "Error saving book: ${book.title}")
            throw e
        }
    }

    override suspend fun removeBook(bookId: Int) {
        return try {
            savedBookDao.deleteById(bookId)
            Timber.d("Book removed: $bookId")
        } catch (e: Exception) {
            Timber.e(e, "Error removing book: $bookId")
            throw e
        }
    }

    override fun getFavoriteBooks(): Flow<List<SavedBookEntity>> {
        return savedBookDao.getAll()
    }

    override suspend fun isFavorite(bookId: Int): Boolean {
        return try {
            savedBookDao.isFavorite(bookId)
        } catch (e: Exception) {
            Timber.e(e, "Error checking if book is favorite: $bookId")
            false
        }
    }

    /**
     * Converts BookRecommendation API model to SavedBookEntity for database storage.
     */
    private fun BookRecommendation.toEntity(): SavedBookEntity {
        return SavedBookEntity(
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
}
