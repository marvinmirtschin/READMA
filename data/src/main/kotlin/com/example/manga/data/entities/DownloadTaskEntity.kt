package com.example.manga.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "download_tasks",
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
        Index(value = ["status"])
    ]
)
data class DownloadTaskEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val mangaId: String,
    val status: String, // "pending", "downloading", "completed", "failed", "cancelled"
    val progress: Int = 0, // 0-100
    val downloadedPages: Int = 0,
    val totalPages: Int = 0,
    val downloadPath: String? = null,
    val createdTime: Long,
    val startedTime: Long? = null,
    val completedTime: Long? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0,
    val priority: Int = 0 // Higher number = higher priority
)

/**
 * Domain model for download tasks.
 */
data class DownloadTask(
    val id: String,
    val chapterId: String,
    val mangaId: String,
    val status: DownloadStatus,
    val progress: Int = 0,
    val downloadedPages: Int = 0,
    val totalPages: Int = 0,
    val downloadPath: String? = null,
    val createdTime: Long,
    val startedTime: Long? = null,
    val completedTime: Long? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0,
    val priority: Int = 0
)

enum class DownloadStatus {
    PENDING,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELLED;
    
    companion object {
        fun fromString(status: String): DownloadStatus {
            return when (status.lowercase()) {
                "pending" -> PENDING
                "downloading" -> DOWNLOADING
                "completed" -> COMPLETED
                "failed" -> FAILED
                "cancelled" -> CANCELLED
                else -> PENDING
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
fun DownloadTaskEntity.toDomain(): DownloadTask {
    return DownloadTask(
        id = id,
        chapterId = chapterId,
        mangaId = mangaId,
        status = DownloadStatus.fromString(status),
        progress = progress,
        downloadedPages = downloadedPages,
        totalPages = totalPages,
        downloadPath = downloadPath,
        createdTime = createdTime,
        startedTime = startedTime,
        completedTime = completedTime,
        errorMessage = errorMessage,
        retryCount = retryCount,
        priority = priority
    )
}

fun DownloadTask.toEntity(): DownloadTaskEntity {
    return DownloadTaskEntity(
        id = id,
        chapterId = chapterId,
        mangaId = mangaId,
        status = status.toString(),
        progress = progress,
        downloadedPages = downloadedPages,
        totalPages = totalPages,
        downloadPath = downloadPath,
        createdTime = createdTime,
        startedTime = startedTime,
        completedTime = completedTime,
        errorMessage = errorMessage,
        retryCount = retryCount,
        priority = priority
    )
}
