package com.example.manga.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manga")
data class MangaEntity(
    @PrimaryKey val id: String,
    val sourceId: String,
    val title: String,
    val author: String?,
    val description: String?,
    val coverUrl: String?,
    val status: String, // "ongoing", "completed", "hiatus", "cancelled"
    val genres: String, // JSON array as string
    val alternativeTitles: String, // JSON array as string
    val lastUpdateTime: Long,
    val addedToLibraryTime: Long?,
    val isFavorite: Boolean = false,
    val totalChapters: Int = 0,
    val readChapters: Int = 0
)

/**
 * Domain model representation of manga.
 */
data class Manga(
    val id: String,
    val sourceId: String,
    val title: String,
    val author: String?,
    val description: String?,
    val coverUrl: String?,
    val status: MangaStatus,
    val genres: List<String>,
    val alternativeTitles: List<String>,
    val lastUpdateTime: Long,
    val addedToLibraryTime: Long?,
    val isFavorite: Boolean = false,
    val totalChapters: Int = 0,
    val readChapters: Int = 0
)

enum class MangaStatus {
    ONGOING,
    COMPLETED,
    HIATUS,
    CANCELLED;
    
    companion object {
        fun fromString(status: String): MangaStatus {
            return when (status.lowercase()) {
                "ongoing" -> ONGOING
                "completed" -> COMPLETED
                "hiatus" -> HIATUS
                "cancelled" -> CANCELLED
                else -> ONGOING
            }
        }
    }
    
    override fun toString(): String {
        return name.lowercase()
    }
}

/**
 * Extension functions for converting between entity and domain models.
 */
fun MangaEntity.toDomain(): Manga {
    // TODO: Parse JSON arrays for genres and alternativeTitles
    val genresList = try {
        // Simple JSON parsing - in real implementation use proper JSON library
        genres.removeSurrounding("[", "]")
            .split(",")
            .map { it.trim().removeSurrounding("\"") }
            .filter { it.isNotEmpty() }
    } catch (e: Exception) {
        emptyList()
    }
    
    val altTitlesList = try {
        alternativeTitles.removeSurrounding("[", "]")
            .split(",")
            .map { it.trim().removeSurrounding("\"") }
            .filter { it.isNotEmpty() }
    } catch (e: Exception) {
        emptyList()
    }
    
    return Manga(
        id = id,
        sourceId = sourceId,
        title = title,
        author = author,
        description = description,
        coverUrl = coverUrl,
        status = MangaStatus.fromString(status),
        genres = genresList,
        alternativeTitles = altTitlesList,
        lastUpdateTime = lastUpdateTime,
        addedToLibraryTime = addedToLibraryTime,
        isFavorite = isFavorite,
        totalChapters = totalChapters,
        readChapters = readChapters
    )
}

fun Manga.toEntity(): MangaEntity {
    // TODO: Use proper JSON serialization
    val genresJson = "[${genres.joinToString(",") { "\"$it\"" }}]"
    val altTitlesJson = "[${alternativeTitles.joinToString(",") { "\"$it\"" }}]"
    
    return MangaEntity(
        id = id,
        sourceId = sourceId,
        title = title,
        author = author,
        description = description,
        coverUrl = coverUrl,
        status = status.toString(),
        genres = genresJson,
        alternativeTitles = altTitlesJson,
        lastUpdateTime = lastUpdateTime,
        addedToLibraryTime = addedToLibraryTime,
        isFavorite = isFavorite,
        totalChapters = totalChapters,
        readChapters = readChapters
    )
}
