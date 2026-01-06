package com.example.smartlibrarian.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.domain.repository.BookRepository
import com.example.smartlibrarian.ui.common.toBookRecommendation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for favorites screen.
 * Manages the display of saved favorite books.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val _favoriteBooks = MutableStateFlow<List<BookRecommendation>>(emptyList())
    val favoriteBooks: StateFlow<List<BookRecommendation>> = _favoriteBooks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadFavorites()
    }

    /**
     * Loads favorite books from the repository.
     * Converts SavedBookEntity to BookRecommendation for UI display.
     */
    private fun loadFavorites() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                bookRepository.getFavoriteBooks().collect { savedBooks ->
                    val recommendations = savedBooks.map { it.toBookRecommendation() }
                    _favoriteBooks.value = recommendations
                    Timber.d("Favorites loaded: ${recommendations.size} books")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading favorites")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Removes a book from favorites.
     *
     * @param bookId The ID of the book to remove.
     */
    fun removeFavorite(bookId: Int) {
        viewModelScope.launch {
            try {
                bookRepository.removeBook(bookId)
                Timber.d("Book removed from favorites: $bookId")
            } catch (e: Exception) {
                Timber.e(e, "Error removing favorite")
            }
        }
    }
}
