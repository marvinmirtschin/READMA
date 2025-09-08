package com.example.manga.data.repository

import com.example.manga.core.Result
import com.example.manga.data.entities.Manga
import kotlinx.coroutines.flow.Flow

interface MangaRepository {
    fun getAllManga(): Flow<List<Manga>>
    fun getFavoriteManga(): Flow<List<Manga>>
    fun searchManga(query: String): Flow<List<Manga>>
    suspend fun getMangaById(mangaId: String): Result<Manga>
    suspend fun addToFavorites(mangaId: String): Result<Unit>
    suspend fun removeFromFavorites(mangaId: String): Result<Unit>
    suspend fun insertManga(manga: Manga): Result<Unit>
    suspend fun insertMangaList(mangaList: List<Manga>): Result<Unit>
    suspend fun updateManga(manga: Manga): Result<Unit>
    suspend fun deleteManga(mangaId: String): Result<Unit>
    suspend fun updateReadProgress(mangaId: String, readChapters: Int): Result<Unit>
    suspend fun getFavoriteCount(): Result<Int>
}

interface ChapterRepository {
    fun getChaptersForManga(mangaId: String): Flow<List<com.example.manga.data.entities.Chapter>>
    fun getDownloadedChaptersForManga(mangaId: String): Flow<List<com.example.manga.data.entities.Chapter>>
    fun getNewChapters(): Flow<List<com.example.manga.data.entities.Chapter>>
    suspend fun getChapterById(chapterId: String): Result<com.example.manga.data.entities.Chapter>
    suspend fun markChapterAsRead(chapterId: String): Result<Unit>
    suspend fun markChapterAsUnread(chapterId: String): Result<Unit>
    suspend fun toggleBookmark(chapterId: String): Result<Unit>
    suspend fun insertChapters(chapters: List<com.example.manga.data.entities.Chapter>): Result<Unit>
    suspend fun updateDownloadStatus(chapterId: String, isDownloaded: Boolean, downloadPath: String?): Result<Unit>
    suspend fun deleteChapter(chapterId: String): Result<Unit>
}

interface ReadingProgressRepository {
    suspend fun getProgressForChapter(chapterId: String): Result<com.example.manga.data.entities.ReadingProgress?>
    fun getProgressForManga(mangaId: String): Flow<List<com.example.manga.data.entities.ReadingProgress>>
    suspend fun updateProgress(progress: com.example.manga.data.entities.ReadingProgress): Result<Unit>
    suspend fun markChapterCompleted(chapterId: String): Result<Unit>
    suspend fun deleteProgress(chapterId: String): Result<Unit>
}

interface DownloadRepository {
    fun getAllDownloadTasks(): Flow<List<com.example.manga.data.entities.DownloadTask>>
    fun getActiveDownloadTasks(): Flow<List<com.example.manga.data.entities.DownloadTask>>
    suspend fun addDownloadTask(task: com.example.manga.data.entities.DownloadTask): Result<Unit>
    suspend fun updateTaskProgress(taskId: String, progress: Int, downloadedPages: Int): Result<Unit>
    suspend fun markTaskCompleted(taskId: String, downloadPath: String): Result<Unit>
    suspend fun markTaskFailed(taskId: String, errorMessage: String): Result<Unit>
    suspend fun cancelTask(taskId: String): Result<Unit>
    suspend fun cancelAllTasks(): Result<Unit>
    suspend fun deleteCompletedTasks(): Result<Unit>
}
