package com.example.smartlibrarian.data.repository

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing search query history.
 * Stores and retrieves the last 20 search queries using SharedPreferences.
 */
@Singleton
class SearchHistoryRepository @Inject constructor(
    @ApplicationContext context: Context
) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "search_history_prefs"
        private const val HISTORY_KEY = "search_history"
        private const val MAX_HISTORY_SIZE = 20
        private const val DELIMITER = "||"
    }

    /**
     * Saves a search query to history.
     * Maintains a list of the last 20 unique queries.
     *
     * @param query The search query to save.
     */
    fun saveQuery(query: String) {
        if (query.isBlank()) return

        try {
            val history = getHistoryList().toMutableList()

            // Remove if already exists to avoid duplicates
            history.remove(query)

            // Add to the beginning
            history.add(0, query)

            // Keep only the last 20 queries
            if (history.size > MAX_HISTORY_SIZE) {
                history.subList(MAX_HISTORY_SIZE, history.size).clear()
            }

            // Save back to SharedPreferences
            val historyString = history.joinToString(DELIMITER)
            sharedPreferences.edit().putString(HISTORY_KEY, historyString).apply()

            Timber.d("Search query saved: $query (Total: ${history.size})")
        } catch (e: Exception) {
            Timber.e(e, "Error saving search query")
        }
    }

    /**
     * Retrieves all saved search queries.
     *
     * @return List of search queries in descending order (most recent first).
     */
    fun getHistory(): List<String> {
        return getHistoryList()
    }

    /**
     * Deletes all search history.
     */
    fun clearHistory() {
        try {
            sharedPreferences.edit().remove(HISTORY_KEY).apply()
            Timber.d("Search history cleared")
        } catch (e: Exception) {
            Timber.e(e, "Error clearing search history")
        }
    }

    /**
     * Deletes a specific query from history.
     *
     * @param query The query to delete.
     */
    fun deleteQuery(query: String) {
        try {
            val history = getHistoryList().toMutableList()
            history.remove(query)

            val historyString = history.joinToString(DELIMITER)
            sharedPreferences.edit().putString(HISTORY_KEY, historyString).apply()

            Timber.d("Search query deleted: $query")
        } catch (e: Exception) {
            Timber.e(e, "Error deleting search query")
        }
    }

    /**
     * Private helper to retrieve history list from SharedPreferences.
     */
    private fun getHistoryList(): List<String> {
        return try {
            val historyString = sharedPreferences.getString(HISTORY_KEY, "") ?: ""
            if (historyString.isBlank()) {
                emptyList()
            } else {
                historyString.split(DELIMITER).filter { it.isNotBlank() }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error retrieving search history")
            emptyList()
        }
    }
}
