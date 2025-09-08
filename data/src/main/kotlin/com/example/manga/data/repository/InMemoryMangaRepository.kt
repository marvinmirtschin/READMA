package com.example.manga.data.repository

import com.example.manga.core.Result
import com.example.manga.data.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * In-memory implementation of repositories for development and preview.
 * TODO: Replace with actual Room-based implementations in production.
 */
class InMemoryMangaRepository : MangaRepository {
    
    private val mangaList = MutableStateFlow(createSampleManga())
    
    override fun getAllManga(): Flow<List<Manga>> = mangaList
    
    override fun getFavoriteManga(): Flow<List<Manga>> = 
        mangaList.map { list -> list.filter { it.isFavorite } }
    
    override fun searchManga(query: String): Flow<List<Manga>> = 
        mangaList.map { list -> 
            list.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.author?.contains(query, ignoreCase = true) == true 
            }
        }
    
    override suspend fun getMangaById(mangaId: String): Result<Manga> {
        val manga = mangaList.value.find { it.id == mangaId }
        return if (manga != null) {
            Result.Success(manga)
        } else {
            Result.Failure(Exception("Manga not found"))
        }
    }
    
    override suspend fun addToFavorites(mangaId: String): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == mangaId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(
                isFavorite = true,
                addedToLibraryTime = System.currentTimeMillis()
            )
            mangaList.value = currentList
            return Result.Success(Unit)
        }
        return Result.Failure(Exception("Manga not found"))
    }
    
    override suspend fun removeFromFavorites(mangaId: String): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == mangaId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(
                isFavorite = false,
                addedToLibraryTime = null
            )
            mangaList.value = currentList
            return Result.Success(Unit)
        }
        return Result.Failure(Exception("Manga not found"))
    }
    
    override suspend fun insertManga(manga: Manga): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        currentList.add(manga)
        mangaList.value = currentList
        return Result.Success(Unit)
    }
    
    override suspend fun insertMangaList(mangaList: List<Manga>): Result<Unit> {
        val currentList = this.mangaList.value.toMutableList()
        currentList.addAll(mangaList)
        this.mangaList.value = currentList
        return Result.Success(Unit)
    }
    
    override suspend fun updateManga(manga: Manga): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == manga.id }
        if (index != -1) {
            currentList[index] = manga
            mangaList.value = currentList
            return Result.Success(Unit)
        }
        return Result.Failure(Exception("Manga not found"))
    }
    
    override suspend fun deleteManga(mangaId: String): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        val removed = currentList.removeIf { it.id == mangaId }
        if (removed) {
            mangaList.value = currentList
            return Result.Success(Unit)
        }
        return Result.Failure(Exception("Manga not found"))
    }
    
    override suspend fun updateReadProgress(mangaId: String, readChapters: Int): Result<Unit> {
        val currentList = mangaList.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == mangaId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(readChapters = readChapters)
            mangaList.value = currentList
            return Result.Success(Unit)
        }
        return Result.Failure(Exception("Manga not found"))
    }
    
    override suspend fun getFavoriteCount(): Result<Int> {
        return Result.Success(mangaList.value.count { it.isFavorite })
    }
    
    private fun createSampleManga(): List<Manga> {
        return listOf(
            Manga(
                id = "manga_1",
                sourceId = "example_source",
                title = "Attack on Titan",
                author = "Hajime Isayama",
                description = "Humanity fights for survival against giant humanoid creatures called Titans.",
                coverUrl = "https://example.com/covers/aot.jpg",
                status = MangaStatus.COMPLETED,
                genres = listOf("Action", "Drama", "Fantasy"),
                alternativeTitles = listOf("Shingeki no Kyojin"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = null,
                isFavorite = false,
                totalChapters = 139,
                readChapters = 0
            ),
            Manga(
                id = "manga_2",
                sourceId = "example_source",
                title = "One Piece",
                author = "Eiichiro Oda",
                description = "Follow Monkey D. Luffy's adventure to become the Pirate King.",
                coverUrl = "https://example.com/covers/onepiece.jpg",
                status = MangaStatus.ONGOING,
                genres = listOf("Action", "Adventure", "Comedy"),
                alternativeTitles = listOf("ワンピース"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = System.currentTimeMillis() - 86400000 * 7,
                isFavorite = true,
                totalChapters = 1050,
                readChapters = 45
            ),
            Manga(
                id = "manga_3",
                sourceId = "example_source",
                title = "Demon Slayer",
                author = "Koyoharu Gotouge",
                description = "A young boy becomes a demon slayer to save his sister.",
                coverUrl = "https://example.com/covers/demonslayer.jpg",
                status = MangaStatus.COMPLETED,
                genres = listOf("Action", "Supernatural", "Historical"),
                alternativeTitles = listOf("Kimetsu no Yaiba", "鬼滅の刃"),
                lastUpdateTime = System.currentTimeMillis() - 86400000 * 2,
                addedToLibraryTime = System.currentTimeMillis() - 86400000 * 3,
                isFavorite = true,
                totalChapters = 205,
                readChapters = 205
            ),
            Manga(
                id = "manga_4",
                sourceId = "example_source",
                title = "My Hero Academia",
                author = "Kohei Horikoshi",
                description = "In a world where superpowers are common, a powerless boy aims to become a hero.",
                coverUrl = "https://example.com/covers/mha.jpg",
                status = MangaStatus.ONGOING,
                genres = listOf("Action", "School", "Superhero"),
                alternativeTitles = listOf("Boku no Hero Academia", "僕のヒーローアカデミア"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = null,
                isFavorite = false,
                totalChapters = 390,
                readChapters = 0
            ),
            Manga(
                id = "manga_5",
                sourceId = "example_source",
                title = "Jujutsu Kaisen",
                author = "Gege Akutami",
                description = "A high school student joins a secret organization to fight cursed spirits.",
                coverUrl = "https://example.com/covers/jjk.jpg",
                status = MangaStatus.ONGOING,
                genres = listOf("Action", "School", "Supernatural"),
                alternativeTitles = listOf("呪術廻戦"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = System.currentTimeMillis() - 86400000 * 5,
                isFavorite = true,
                totalChapters = 240,
                readChapters = 120
            )
        )
    }
}

/**
 * Stub implementations for other repositories.
 * TODO: Implement full functionality with Room DAOs.
 */
class InMemoryChapterRepository : ChapterRepository {
    
    private val chaptersMap = mutableMapOf<String, List<Chapter>>()
    
    init {
        // Initialize with sample chapters for preview manga
        chaptersMap["manga_1"] = createSampleChapters("manga_1", 139)
        chaptersMap["manga_2"] = createSampleChapters("manga_2", 50) // Limited for demo
        chaptersMap["manga_3"] = createSampleChapters("manga_3", 205)
        chaptersMap["manga_4"] = createSampleChapters("manga_4", 30) // Limited for demo
        chaptersMap["manga_5"] = createSampleChapters("manga_5", 40) // Limited for demo
    }
    
    override fun getChaptersForManga(mangaId: String): Flow<List<Chapter>> {
        return MutableStateFlow(chaptersMap[mangaId] ?: emptyList())
    }
    
    override fun getDownloadedChaptersForManga(mangaId: String): Flow<List<Chapter>> {
        return MutableStateFlow(
            chaptersMap[mangaId]?.filter { it.isDownloaded } ?: emptyList()
        )
    }
    
    override fun getNewChapters(): Flow<List<Chapter>> {
        return MutableStateFlow(
            chaptersMap.values.flatten().filter { it.isNew }
        )
    }
    
    override suspend fun getChapterById(chapterId: String): Result<Chapter> {
        val chapter = chaptersMap.values.flatten().find { it.id == chapterId }
        return if (chapter != null) {
            Result.Success(chapter)
        } else {
            Result.Failure(Exception("Chapter not found"))
        }
    }
    
    // TODO: Implement remaining methods
    override suspend fun markChapterAsRead(chapterId: String): Result<Unit> = Result.Success(Unit)
    override suspend fun markChapterAsUnread(chapterId: String): Result<Unit> = Result.Success(Unit)
    override suspend fun toggleBookmark(chapterId: String): Result<Unit> = Result.Success(Unit)
    override suspend fun insertChapters(chapters: List<Chapter>): Result<Unit> = Result.Success(Unit)
    override suspend fun updateDownloadStatus(chapterId: String, isDownloaded: Boolean, downloadPath: String?): Result<Unit> = Result.Success(Unit)
    override suspend fun deleteChapter(chapterId: String): Result<Unit> = Result.Success(Unit)
    
    private fun createSampleChapters(mangaId: String, count: Int): List<Chapter> {
        return (1..count).map { i ->
            Chapter(
                id = "${mangaId}_chapter_$i",
                mangaId = mangaId,
                sourceChapterId = "source_chapter_$i",
                title = "Chapter $i",
                chapterNumber = i.toFloat(),
                volumeNumber = (i - 1) / 10 + 1,
                scanlator = "Example Scanlation Group",
                publishedDate = System.currentTimeMillis() - (count - i) * 86400000L,
                uploadDate = System.currentTimeMillis() - (count - i) * 86400000L,
                pageCount = 20,
                isDownloaded = i <= 5, // First 5 chapters downloaded
                downloadPath = if (i <= 5) "/storage/manga/$mangaId/chapter_$i.cbz" else null,
                isRead = i <= (if (mangaId == "manga_3") count else count / 4), // Some read
                isBookmarked = false,
                lastReadTime = if (i <= count / 4) System.currentTimeMillis() - (count - i) * 86400000L else null,
                isNew = i > count - 3 // Last 3 chapters are new
            )
        }
    }
}

class InMemoryReadingProgressRepository : ReadingProgressRepository {
    override suspend fun getProgressForChapter(chapterId: String): Result<ReadingProgress?> = Result.Success(null)
    override fun getProgressForManga(mangaId: String): Flow<List<ReadingProgress>> = MutableStateFlow(emptyList())
    override suspend fun updateProgress(progress: ReadingProgress): Result<Unit> = Result.Success(Unit)
    override suspend fun markChapterCompleted(chapterId: String): Result<Unit> = Result.Success(Unit)
    override suspend fun deleteProgress(chapterId: String): Result<Unit> = Result.Success(Unit)
}

class InMemoryDownloadRepository : DownloadRepository {
    override fun getAllDownloadTasks(): Flow<List<DownloadTask>> = MutableStateFlow(emptyList())
    override fun getActiveDownloadTasks(): Flow<List<DownloadTask>> = MutableStateFlow(emptyList())
    override suspend fun addDownloadTask(task: DownloadTask): Result<Unit> = Result.Success(Unit)
    override suspend fun updateTaskProgress(taskId: String, progress: Int, downloadedPages: Int): Result<Unit> = Result.Success(Unit)
    override suspend fun markTaskCompleted(taskId: String, downloadPath: String): Result<Unit> = Result.Success(Unit)
    override suspend fun markTaskFailed(taskId: String, errorMessage: String): Result<Unit> = Result.Success(Unit)
    override suspend fun cancelTask(taskId: String): Result<Unit> = Result.Success(Unit)
    override suspend fun cancelAllTasks(): Result<Unit> = Result.Success(Unit)
    override suspend fun deleteCompletedTasks(): Result<Unit> = Result.Success(Unit)
}
