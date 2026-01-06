package com.example.smartlibrarian.di

import android.content.Context
import androidx.room.Room
import com.example.smartlibrarian.data.db.AppDatabase
import com.example.smartlibrarian.data.db.SavedBookDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module for database-related dependencies.
 * Provides Room Database instance and DAOs.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DB_NAME = "smartlibrarian_db"

    /**
     * Provides the Room Database instance.
     * Uses singleton pattern to ensure only one database instance exists.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DB_NAME
        ).build()
    }

    /**
     * Provides SavedBookDao from the database.
     */
    @Provides
    @Singleton
    fun provideSavedBookDao(database: AppDatabase): SavedBookDao {
        return database.savedBookDao()
    }
}
