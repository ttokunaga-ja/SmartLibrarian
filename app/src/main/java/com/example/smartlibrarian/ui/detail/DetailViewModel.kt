package com.example.smartlibrarian.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlibrarian.data.db.SavedBookEntity
import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.domain.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for book detail screen.
 * Manages favorite state and provides book information from navigation arguments.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository
) : ViewModel() {

    // Retrieve book from navigation arguments
    val book: BookRecommendation? = savedStateHandle.get("book")

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    init {
        book?.let { checkFavoriteStatus(it.bookId) }
    }

    /**
     * Checks if the book is currently saved as favorite.
     */
    private fun checkFavoriteStatus(bookId: Int) {
        viewModelScope.launch {
            try {
                val favorite = bookRepository.isFavorite(bookId)
                _isFavorite.value = favorite
                Timber.d("Favorite status for book $bookId: $favorite")
            } catch (e: Exception) {
                Timber.e(e, "Error checking favorite status")
            }
        }
    }

    /**
     * Toggles the favorite state of the book.
     * Saves to database if not favorite, removes if favorite.
     */
    fun toggleFavorite() {
        book?.let { book ->
            viewModelScope.launch {
                try {
                    if (_isFavorite.value) {
                        // Remove from favorites
                        bookRepository.removeBook(book.bookId)
                        _isFavorite.value = false
                        Timber.d("Book removed from favorites: ${book.title}")
                    } else {
                        // Add to favorites
                        bookRepository.saveBook(book)
                        _isFavorite.value = true
                        Timber.d("Book added to favorites: ${book.title}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error toggling favorite")
                }
            }
        }
    }

    /**
     * Converts BookRecommendation to SavedBookEntity for database operations.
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
