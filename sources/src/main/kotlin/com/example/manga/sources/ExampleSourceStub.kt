package com.example.manga.sources

import com.example.manga.core.Result
import com.example.manga.data.entities.*
import kotlinx.coroutines.delay

/**
 * Example stub implementation of a manga source for development and testing.
 * TODO: Replace with real source implementations.
 */
class ExampleSourceStub : Source {
    
    override val id = "example_source"
    override val name = "Example Source"
    override val baseUrl = "https://example.com"
    override val language = "en"
    override val supportsSearch = true
    
    override suspend fun search(query: String, page: Int): Result<List<MangaSearchResult>> {
        // Simulate network delay
        delay(500)
        
        val results = sampleMangaSearchResults.filter { 
            it.title.contains(query, ignoreCase = true) ||
            it.author?.contains(query, ignoreCase = true) == true
        }
        
        return Result.Success(results)
    }
    
    override suspend fun getManga(mangaId: String): Result<Manga> {
        delay(300)
        
        val manga = when (mangaId) {
            "manga_1" -> Manga(
                id = "manga_1",
                sourceId = id,
                title = "Attack on Titan",
                author = "Hajime Isayama",
                description = "Humanity fights for survival against giant humanoid creatures called Titans. " +
                        "Eren Yeager and his friends join the military to fight back against these monsters.",
                coverUrl = "https://example.com/covers/aot.jpg",
                status = MangaStatus.COMPLETED,
                genres = listOf("Action", "Drama", "Fantasy", "Military"),
                alternativeTitles = listOf("Shingeki no Kyojin", "進撃の巨人"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = null,
                isFavorite = false,
                totalChapters = 139,
                readChapters = 0
            )
            "manga_2" -> Manga(
                id = "manga_2",
                sourceId = id,
                title = "One Piece",
                author = "Eiichiro Oda",
                description = "Follow Monkey D. Luffy's adventure as he searches for the legendary treasure " +
                        "known as One Piece to become the next Pirate King.",
                coverUrl = "https://example.com/covers/onepiece.jpg",
                status = MangaStatus.ONGOING,
                genres = listOf("Action", "Adventure", "Comedy", "Shounen"),
                alternativeTitles = listOf("ワンピース"),
                lastUpdateTime = System.currentTimeMillis() - 86400000,
                addedToLibraryTime = null,
                isFavorite = false,
                totalChapters = 1050,
                readChapters = 0
            )
            else -> return Result.Failure(SourceException("Manga not found", id))
        }
        
        return Result.Success(manga)
    }
    
    override suspend fun getChapters(mangaId: String): Result<List<Chapter>> {
        delay(400)
        
        val chapterCount = when (mangaId) {
            "manga_1" -> 10 // Limit for demo
            "manga_2" -> 15 // Limit for demo
            else -> return Result.Failure(SourceException("Manga not found", id))
        }
        
        val chapters = (1..chapterCount).map { i ->
            Chapter(
                id = "${mangaId}_chapter_$i",
                mangaId = mangaId,
                sourceChapterId = "source_chapter_$i",
                title = "Chapter $i",
                chapterNumber = i.toFloat(),
                volumeNumber = (i - 1) / 10 + 1,
                scanlator = "Example Scanlation Group",
                publishedDate = System.currentTimeMillis() - (chapterCount - i) * 86400000L,
                uploadDate = System.currentTimeMillis() - (chapterCount - i) * 86400000L,
                pageCount = 20,
                isDownloaded = false,
                downloadPath = null,
                isRead = false,
                isBookmarked = false,
                lastReadTime = null,
                isNew = i > chapterCount - 3 // Last 3 chapters are new
            )
        }
        
        return Result.Success(chapters)
    }
    
    override suspend fun getPages(chapterId: String): Result<List<String>> {
        delay(200)
        
        // Generate 5 sample page URLs
        val pages = (1..5).map { pageNum ->
            "https://example.com/manga/pages/${chapterId}_page_$pageNum.jpg"
        }
        
        return Result.Success(pages)
    }
    
    override suspend fun getPopularManga(page: Int): Result<List<MangaSearchResult>> {
        delay(600)
        return Result.Success(sampleMangaSearchResults.take(10))
    }
    
    override suspend fun getLatestUpdates(page: Int): Result<List<MangaSearchResult>> {
        delay(500)
        return Result.Success(sampleMangaSearchResults.sortedByDescending { it.lastUpdateTime }.take(8))
    }
    
    private val sampleMangaSearchResults = listOf(
        MangaSearchResult(
            id = "manga_1",
            title = "Attack on Titan",
            author = "Hajime Isayama",
            coverUrl = "https://example.com/covers/aot.jpg",
            description = "Humanity fights for survival against giant humanoid creatures.",
            status = "Completed",
            lastUpdateTime = System.currentTimeMillis() - 86400000
        ),
        MangaSearchResult(
            id = "manga_2",
            title = "One Piece",
            author = "Eiichiro Oda",
            coverUrl = "https://example.com/covers/onepiece.jpg",
            description = "Follow Monkey D. Luffy's adventure to become the Pirate King.",
            status = "Ongoing",
            lastUpdateTime = System.currentTimeMillis() - 86400000
        ),
        MangaSearchResult(
            id = "manga_3",
            title = "Demon Slayer",
            author = "Koyoharu Gotouge",
            coverUrl = "https://example.com/covers/demonslayer.jpg",
            description = "A young boy becomes a demon slayer to save his sister.",
            status = "Completed",
            lastUpdateTime = System.currentTimeMillis() - 86400000 * 2
        ),
        MangaSearchResult(
            id = "manga_4",
            title = "My Hero Academia",
            author = "Kohei Horikoshi",
            coverUrl = "https://example.com/covers/mha.jpg",
            description = "In a world of superpowers, a powerless boy aims to become a hero.",
            status = "Ongoing",
            lastUpdateTime = System.currentTimeMillis() - 86400000
        ),
        MangaSearchResult(
            id = "manga_5",
            title = "Jujutsu Kaisen",
            author = "Gege Akutami",
            coverUrl = "https://example.com/covers/jjk.jpg",
            description = "A high school student joins a secret organization to fight cursed spirits.",
            status = "Ongoing",
            lastUpdateTime = System.currentTimeMillis() - 86400000
        ),
        MangaSearchResult(
            id = "manga_6",
            title = "Chainsaw Man",
            author = "Tatsuki Fujimoto",
            coverUrl = "https://example.com/covers/chainsaw.jpg",
            description = "A young devil hunter with a chainsaw for a heart.",
            status = "Ongoing",
            lastUpdateTime = System.currentTimeMillis() - 86400000 * 3
        ),
        MangaSearchResult(
            id = "manga_7",
            title = "Spy x Family",
            author = "Tatsuya Endo",
            coverUrl = "https://example.com/covers/spyfamily.jpg",
            description = "A spy, an assassin, and a telepath form an unlikely family.",
            status = "Ongoing",
            lastUpdateTime = System.currentTimeMillis() - 86400000 * 2
        ),
        MangaSearchResult(
            id = "manga_8",
            title = "Tokyo Ghoul",
            author = "Sui Ishida",
            coverUrl = "https://example.com/covers/tokyoghoul.jpg",
            description = "A college student becomes a half-ghoul in a world where ghouls exist.",
            status = "Completed",
            lastUpdateTime = System.currentTimeMillis() - 86400000 * 5
        )
    )
}
