package com.example.smartlibrarian.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartlibrarian.data.model.BookRecommendation
import com.example.smartlibrarian.data.repository.SearchHistoryRepository
import com.example.smartlibrarian.domain.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for search screen.
 * Represents different states during book search operation.
 */
sealed class SearchUiState {
    object Initial : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val books: List<BookRecommendation>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
    object Empty : SearchUiState()
}

/**
 * ViewModel for search functionality.
 * Manages search query input and book recommendation fetching.
 * Also manages search query history.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    init {
        loadSearchHistory()
    }

    /**
     * Loads search history from repository.
     */
    private fun loadSearchHistory() {
        viewModelScope.launch {
            try {
                val history = searchHistoryRepository.getHistory()
                _searchHistory.value = history
                Timber.d("Search history loaded: ${history.size} items")
            } catch (e: Exception) {
                Timber.e(e, "Error loading search history")
            }
        }
    }

    /**
     * Fetches book recommendations for the given search query.
     * Also saves the query to search history.
     * Updates UI state based on the result (Loading -> Success/Error/Empty).
     *
     * @param query Natural language search query (e.g., "並行処理のデザインパターン")
     */
    fun searchBooks(query: String) {
        // Input validation
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Error("検索ワードを入力してください")
            return
        }

        // Save to history
        searchHistoryRepository.saveQuery(query)
        loadSearchHistory()

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            try {
                val recommendations = bookRepository.getRecommendations(query)
                _uiState.value = if (recommendations.isEmpty()) {
                    SearchUiState.Empty
                } else {
                    SearchUiState.Success(recommendations)
                }
                Timber.d("Search successful: ${recommendations.size} books found")
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is java.net.SocketTimeoutException -> "応答がありません。タイムアウトしました。"
                    is java.net.ConnectException -> "サーバーに接続できません。"
                    else -> "エラーが発生しました：${e.message}"
                }
                _uiState.value = SearchUiState.Error(errorMessage)
                Timber.e(e, "Search failed for query: $query")
            }
        }
    }

    /**
     * Clears the current search state and returns to initial state.
     */
    fun clearSearch() {
        _uiState.value = SearchUiState.Initial
    }
}
