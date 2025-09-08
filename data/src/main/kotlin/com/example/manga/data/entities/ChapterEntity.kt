package com.example.manga.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = MangaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mangaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mangaId"]),
        Index(value = ["chapterNumber"])
    ]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val mangaId: String,
    val sourceChapterId: String,
    val title: String,
    val chapterNumber: Float,
    val volumeNumber: Int?,
    val scanlator: String?,
    val publishedDate: Long?,
    val uploadDate: Long,
    val pageCount: Int = 0,
    val isDownloaded: Boolean = false,
    val downloadPath: String? = null,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false,
    val lastReadTime: Long? = null,
    val isNew: Boolean = true
)

/**
 * Domain model for chapters.
 */
data class Chapter(
    val id: String,
    val mangaId: String,
    val sourceChapterId: String,
    val title: String,
    val chapterNumber: Float,
    val volumeNumber: Int?,
    val scanlator: String?,
    val publishedDate: Long?,
    val uploadDate: Long,
    val pageCount: Int = 0,
    val isDownloaded: Boolean = false,
    val downloadPath: String? = null,
    val isRead: Boolean = false,
    val isBookmarked: Boolean = false,
    val lastReadTime: Long? = null,
    val isNew: Boolean = true
)

/**
 * Extension functions for converting between entity and domain models.
 */
fun ChapterEntity.toDomain(): Chapter {
    return Chapter(
        id = id,
        mangaId = mangaId,
        sourceChapterId = sourceChapterId,
        title = title,
        chapterNumber = chapterNumber,
        volumeNumber = volumeNumber,
        scanlator = scanlator,
        publishedDate = publishedDate,
        uploadDate = uploadDate,
        pageCount = pageCount,
        isDownloaded = isDownloaded,
        downloadPath = downloadPath,
        isRead = isRead,
        isBookmarked = isBookmarked,
        lastReadTime = lastReadTime,
        isNew = isNew
    )
}

fun Chapter.toEntity(): ChapterEntity {
    return ChapterEntity(
        id = id,
        mangaId = mangaId,
        sourceChapterId = sourceChapterId,
        title = title,
        chapterNumber = chapterNumber,
        volumeNumber = volumeNumber,
        scanlator = scanlator,
        publishedDate = publishedDate,
        uploadDate = uploadDate,
        pageCount = pageCount,
        isDownloaded = isDownloaded,
        downloadPath = downloadPath,
        isRead = isRead,
        isBookmarked = isBookmarked,
        lastReadTime = lastReadTime,
        isNew = isNew
    )
}
