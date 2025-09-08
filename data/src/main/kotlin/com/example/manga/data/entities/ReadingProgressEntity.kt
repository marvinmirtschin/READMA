package com.example.manga.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reading_progress",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["mangaId"])
    ]
)
data class ReadingProgressEntity(
    @PrimaryKey val id: String,
    val mangaId: String,
    val chapterId: String,
    val pageIndex: Int,
    val totalPages: Int,
    val progressPercent: Float, // 0.0 to 1.0
    val readingTime: Long, // milliseconds spent reading
    val lastReadTimestamp: Long,
    val isCompleted: Boolean = false
)

/**
 * Domain model for reading progress.
 */
data class ReadingProgress(
    val id: String,
    val mangaId: String,
    val chapterId: String,
    val pageIndex: Int,
    val totalPages: Int,
    val progressPercent: Float,
    val readingTime: Long,
    val lastReadTimestamp: Long,
    val isCompleted: Boolean = false
)

/**
 * Extension functions for converting between entity and domain models.
 */
fun ReadingProgressEntity.toDomain(): ReadingProgress {
    return ReadingProgress(
        id = id,
        mangaId = mangaId,
        chapterId = chapterId,
        pageIndex = pageIndex,
        totalPages = totalPages,
        progressPercent = progressPercent,
        readingTime = readingTime,
        lastReadTimestamp = lastReadTimestamp,
        isCompleted = isCompleted
    )
}

fun ReadingProgress.toEntity(): ReadingProgressEntity {
    return ReadingProgressEntity(
        id = id,
        mangaId = mangaId,
        chapterId = chapterId,
        pageIndex = pageIndex,
        totalPages = totalPages,
        progressPercent = progressPercent,
        readingTime = readingTime,
        lastReadTimestamp = lastReadTimestamp,
        isCompleted = isCompleted
    )
}
