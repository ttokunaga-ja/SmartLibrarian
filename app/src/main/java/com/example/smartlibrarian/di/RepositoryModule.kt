package com.example.smartlibrarian.di

import com.example.smartlibrarian.data.api.BookApiService
import com.example.smartlibrarian.data.repository.BookRepositoryImpl
import com.example.smartlibrarian.domain.repository.BookRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Hilt Module for repository and API service dependencies.
 * Provides Retrofit API service and binds repository implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    /**
     * Provides BookApiService instance from Retrofit.
     */
    @Provides
    @Singleton
    fun provideBookApiService(retrofit: Retrofit): BookApiService {
        return retrofit.create(BookApiService::class.java)
    }
}

/**
 * Binding module for repository implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingModule {

    /**
     * Binds BookRepositoryImpl to BookRepository interface.
     */
    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository
}
