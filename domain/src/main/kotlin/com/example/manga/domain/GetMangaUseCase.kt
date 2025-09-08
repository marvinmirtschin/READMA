package com.example.manga.domain

import com.example.manga.core.Result
import com.example.manga.data.entities.Manga
import com.example.manga.data.repository.MangaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetMangaUseCase @Inject constructor(
    private val mangaRepository: MangaRepository
) {
    
    /**
     * Gets all manga from the repository.
     */
    fun getAllManga(): Flow<List<Manga>> {
        return mangaRepository.getAllManga()
    }
    
    /**
     * Gets favorite manga from the repository.
     */
    fun getFavoriteManga(): Flow<List<Manga>> {
        return mangaRepository.getFavoriteManga()
    }
    
    /**
     * Searches for manga by query.
     */
    fun searchManga(query: String): Flow<List<Manga>> {
        return mangaRepository.searchManga(query)
    }
    
    /**
     * Gets a specific manga by ID.
     */
    suspend fun getMangaById(mangaId: String): Result<Manga> {
        return mangaRepository.getMangaById(mangaId)
    }
}

@Singleton
class GetChaptersUseCase @Inject constructor(
    private val chapterRepository: com.example.manga.data.repository.ChapterRepository
) {
    
    /**
     * Gets all chapters for a specific manga.
     */
    fun getChaptersForManga(mangaId: String): Flow<List<com.example.manga.data.entities.Chapter>> {
        return chapterRepository.getChaptersForManga(mangaId)
    }
    
    /**
     * Gets downloaded chapters for a specific manga.
     */
    fun getDownloadedChaptersForManga(mangaId: String): Flow<List<com.example.manga.data.entities.Chapter>> {
        return chapterRepository.getDownloadedChaptersForManga(mangaId)
    }
    
    /**
     * Gets new chapters across all manga.
     */
    fun getNewChapters(): Flow<List<com.example.manga.data.entities.Chapter>> {
        return chapterRepository.getNewChapters()
    }
    
    /**
     * Gets a specific chapter by ID.
     */
    suspend fun getChapterById(chapterId: String): Result<com.example.manga.data.entities.Chapter> {
        return chapterRepository.getChapterById(chapterId)
    }
}

@Singleton
class MarkChapterReadUseCase @Inject constructor(
    private val chapterRepository: com.example.manga.data.repository.ChapterRepository,
    private val mangaRepository: MangaRepository,
    private val readingProgressRepository: com.example.manga.data.repository.ReadingProgressRepository
) {
    
    /**
     * Marks a chapter as read and updates reading progress.
     */
    suspend fun markAsRead(chapterId: String): Result<Unit> {
        val chapterResult = chapterRepository.getChapterById(chapterId)
        if (chapterResult is Result.Failure) {
            return chapterResult
        }
        
        val chapter = (chapterResult as Result.Success).data
        
        // Mark chapter as read
        val markResult = chapterRepository.markChapterAsRead(chapterId)
        if (markResult is Result.Failure) {
            return markResult
        }
        
        // Mark reading progress as completed
        readingProgressRepository.markChapterCompleted(chapterId)
        
        // TODO: Update manga read chapter count
        // This would require getting current read count and incrementing
        
        return Result.Success(Unit)
    }
    
    /**
     * Marks a chapter as unread.
     */
    suspend fun markAsUnread(chapterId: String): Result<Unit> {
        return chapterRepository.markChapterAsUnread(chapterId)
    }
}
