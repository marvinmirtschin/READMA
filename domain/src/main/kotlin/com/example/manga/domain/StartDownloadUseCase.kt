package com.example.manga.domain

import com.example.manga.core.Result
import com.example.manga.data.entities.DownloadTask
import com.example.manga.data.entities.DownloadStatus
import com.example.manga.data.repository.DownloadRepository
import com.example.manga.data.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StartDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val chapterRepository: ChapterRepository
) {
    
    /**
     * Starts downloading a single chapter.
     */
    suspend fun downloadChapter(chapterId: String): Result<Unit> {
        val chapterResult = chapterRepository.getChapterById(chapterId)
        if (chapterResult is Result.Failure) {
            return chapterResult
        }
        
        val chapter = (chapterResult as Result.Success).data
        
        val downloadTask = DownloadTask(
            id = UUID.randomUUID().toString(),
            chapterId = chapterId,
            mangaId = chapter.mangaId,
            status = DownloadStatus.PENDING,
            progress = 0,
            downloadedPages = 0,
            totalPages = chapter.pageCount,
            downloadPath = null,
            createdTime = System.currentTimeMillis(),
            startedTime = null,
            completedTime = null,
            errorMessage = null,
            retryCount = 0,
            priority = 0
        )
        
        return downloadRepository.addDownloadTask(downloadTask)
    }
    
    /**
     * Starts downloading multiple chapters.
     */
    suspend fun downloadChapters(chapterIds: List<String>): Result<Unit> {
        for ((index, chapterId) in chapterIds.withIndex()) {
            val chapterResult = chapterRepository.getChapterById(chapterId)
            if (chapterResult is Result.Failure) {
                continue // Skip failed chapters
            }
            
            val chapter = (chapterResult as Result.Success).data
            
            val downloadTask = DownloadTask(
                id = UUID.randomUUID().toString(),
                chapterId = chapterId,
                mangaId = chapter.mangaId,
                status = DownloadStatus.PENDING,
                progress = 0,
                downloadedPages = 0,
                totalPages = chapter.pageCount,
                downloadPath = null,
                createdTime = System.currentTimeMillis(),
                startedTime = null,
                completedTime = null,
                errorMessage = null,
                retryCount = 0,
                priority = chapterIds.size - index // Higher priority for earlier chapters
            )
            
            downloadRepository.addDownloadTask(downloadTask)
        }
        
        return Result.Success(Unit)
    }
    
    /**
     * Gets all download tasks.
     */
    fun getAllDownloadTasks(): Flow<List<DownloadTask>> {
        return downloadRepository.getAllDownloadTasks()
    }
    
    /**
     * Gets active download tasks.
     */
    fun getActiveDownloadTasks(): Flow<List<DownloadTask>> {
        return downloadRepository.getActiveDownloadTasks()
    }
    
    /**
     * Cancels a download task.
     */
    suspend fun cancelDownload(taskId: String): Result<Unit> {
        return downloadRepository.cancelTask(taskId)
    }
    
    /**
     * Cancels all download tasks.
     */
    suspend fun cancelAllDownloads(): Result<Unit> {
        return downloadRepository.cancelAllTasks()
    }
}

@Singleton
class ManageFavoritesUseCase @Inject constructor(
    private val mangaRepository: com.example.manga.data.repository.MangaRepository
) {
    
    /**
     * Adds a manga to favorites.
     */
    suspend fun addToFavorites(mangaId: String): Result<Unit> {
        return mangaRepository.addToFavorites(mangaId)
    }
    
    /**
     * Removes a manga from favorites.
     */
    suspend fun removeFromFavorites(mangaId: String): Result<Unit> {
        return mangaRepository.removeFromFavorites(mangaId)
    }
    
    /**
     * Gets favorite manga count.
     */
    suspend fun getFavoriteCount(): Result<Int> {
        return mangaRepository.getFavoriteCount()
    }
}
