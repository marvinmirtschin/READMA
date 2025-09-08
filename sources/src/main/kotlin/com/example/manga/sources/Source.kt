package com.example.manga.sources

import com.example.manga.core.Result
import com.example.manga.data.entities.Manga
import com.example.manga.data.entities.Chapter

/**
 * Interface for manga sources that can scrape or fetch manga data.
 */
interface Source {
    
    /**
     * Unique identifier for this source.
     */
    val id: String
    
    /**
     * Human-readable name of the source.
     */
    val name: String
    
    /**
     * Base URL of the source website.
     */
    val baseUrl: String
    
    /**
     * Language of the manga content (ISO 639-1 code).
     */
    val language: String
    
    /**
     * Whether this source supports searching.
     */
    val supportsSearch: Boolean
    
    /**
     * Searches for manga based on a query string.
     * 
     * @param query The search query
     * @param page The page number for pagination (1-based)
     * @return Result containing a list of manga search results
     */
    suspend fun search(query: String, page: Int = 1): Result<List<MangaSearchResult>>
    
    /**
     * Gets detailed information about a specific manga.
     * 
     * @param mangaId The manga ID from the source
     * @return Result containing the manga details
     */
    suspend fun getManga(mangaId: String): Result<Manga>
    
    /**
     * Gets the list of chapters for a specific manga.
     * 
     * @param mangaId The manga ID from the source
     * @return Result containing a list of chapters
     */
    suspend fun getChapters(mangaId: String): Result<List<Chapter>>
    
    /**
     * Gets the list of page URLs for a specific chapter.
     * 
     * @param chapterId The chapter ID from the source
     * @return Result containing a list of page image URLs
     */
    suspend fun getPages(chapterId: String): Result<List<String>>
    
    /**
     * Gets popular manga from the source.
     * 
     * @param page The page number for pagination (1-based)
     * @return Result containing a list of popular manga
     */
    suspend fun getPopularManga(page: Int = 1): Result<List<MangaSearchResult>>
    
    /**
     * Gets latest manga updates from the source.
     * 
     * @param page The page number for pagination (1-based)
     * @return Result containing a list of recently updated manga
     */
    suspend fun getLatestUpdates(page: Int = 1): Result<List<MangaSearchResult>>
}

/**
 * Simplified manga information for search results and listings.
 */
data class MangaSearchResult(
    val id: String,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val description: String?,
    val status: String?,
    val lastUpdateTime: Long? = null
)

/**
 * Configuration for source HTTP requests.
 */
data class SourceConfig(
    val userAgent: String = "Mozilla/5.0 (Android 13; Mobile; rv:109.0) Gecko/119.0 Firefox/119.0",
    val timeoutMs: Long = 30_000,
    val maxRetries: Int = 3,
    val respectRobotsTxt: Boolean = true,
    val rateLimitMs: Long = 1000
)

/**
 * Exception thrown when a source operation fails.
 */
class SourceException(
    message: String,
    val sourceId: String,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Exception thrown when rate limiting is encountered.
 */
class RateLimitException(
    val retryAfterMs: Long,
    val sourceId: String
) : SourceException("Rate limit exceeded for source $sourceId", sourceId)

/**
 * Exception thrown when a source is temporarily unavailable.
 */
class SourceUnavailableException(
    val sourceId: String,
    cause: Throwable? = null
) : SourceException("Source $sourceId is temporarily unavailable", sourceId, cause)
