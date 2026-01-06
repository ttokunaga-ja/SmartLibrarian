package com.example.smartlibrarian.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for saved books operations.
 * Provides methods to insert, delete, and query saved books from Room database.
 */
@Dao
interface SavedBookDao {

    /**
     * Inserts a book into the saved_books table.
     * If the book already exists (same bookId), it will be replaced.
     *
     * @param book The book entity to insert.
     */
    @Insert
    suspend fun insert(book: SavedBookEntity)

    /**
     * Deletes a book from the saved_books table.
     *
     * @param book The book entity to delete.
     */
    @Delete
    suspend fun delete(book: SavedBookEntity)

    /**
     * Retrieves all saved books as a Flow for reactive updates.
     *
     * @return Flow of list of saved books.
     */
    @Query("SELECT * FROM saved_books ORDER BY savedAt DESC")
    fun getAll(): Flow<List<SavedBookEntity>>

    /**
     * Checks if a specific book is saved as a favorite.
     *
     * @param bookId The ID of the book to check.
     * @return true if the book exists in saved_books, false otherwise.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM saved_books WHERE bookId = :bookId)")
    suspend fun isFavorite(bookId: Int): Boolean

    /**
     * Retrieves a specific saved book by its ID.
     *
     * @param bookId The ID of the book to retrieve.
     * @return The saved book entity, or null if not found.
     */
    @Query("SELECT * FROM saved_books WHERE bookId = :bookId")
    suspend fun getById(bookId: Int): SavedBookEntity?

    /**
     * Deletes a book by its ID.
     *
     * @param bookId The ID of the book to delete.
     */
    @Query("DELETE FROM saved_books WHERE bookId = :bookId")
    suspend fun deleteById(bookId: Int)
}
