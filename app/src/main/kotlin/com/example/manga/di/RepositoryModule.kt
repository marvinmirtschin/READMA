package com.example.manga.di

import com.example.manga.data.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindMangaRepository(
        inMemoryMangaRepository: InMemoryMangaRepository
    ): MangaRepository
    
    @Binds
    @Singleton
    abstract fun bindChapterRepository(
        inMemoryChapterRepository: InMemoryChapterRepository
    ): ChapterRepository
    
    @Binds
    @Singleton
    abstract fun bindReadingProgressRepository(
        inMemoryReadingProgressRepository: InMemoryReadingProgressRepository
    ): ReadingProgressRepository
    
    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        inMemoryDownloadRepository: InMemoryDownloadRepository
    ): DownloadRepository
}
