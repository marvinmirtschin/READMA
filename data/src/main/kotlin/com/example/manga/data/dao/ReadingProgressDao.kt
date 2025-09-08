package com.example.manga.data.dao

import androidx.room.*
import com.example.manga.data.entities.ReadingProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    
    @Query("SELECT * FROM reading_progress WHERE chapterId = :chapterId")
    suspend fun getProgressForChapter(chapterId: String): ReadingProgressEntity?
    
    @Query("SELECT * FROM reading_progress WHERE mangaId = :mangaId ORDER BY lastReadTimestamp DESC")
    fun getProgressForManga(mangaId: String): Flow<List<ReadingProgressEntity>>
    
    @Query("SELECT * FROM reading_progress WHERE lastReadTimestamp > :timestamp ORDER BY lastReadTimestamp DESC")
    fun getRecentProgress(timestamp: Long): Flow<List<ReadingProgressEntity>>
    
    @Query("SELECT * FROM reading_progress WHERE isCompleted = 0 ORDER BY lastReadTimestamp DESC")
    fun getIncompleteProgress(): Flow<List<ReadingProgressEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingProgressEntity)
    
    @Update
    suspend fun updateProgress(progress: ReadingProgressEntity)
    
    @Query("UPDATE reading_progress SET pageIndex = :pageIndex, progressPercent = :progressPercent, lastReadTimestamp = :timestamp WHERE chapterId = :chapterId")
    suspend fun updatePageProgress(chapterId: String, pageIndex: Int, progressPercent: Float, timestamp: Long)
    
    @Query("UPDATE reading_progress SET isCompleted = :isCompleted, progressPercent = 1.0, lastReadTimestamp = :timestamp WHERE chapterId = :chapterId")
    suspend fun markChapterCompleted(chapterId: String, isCompleted: Boolean, timestamp: Long)
    
    @Query("UPDATE reading_progress SET readingTime = readingTime + :additionalTime WHERE chapterId = :chapterId")
    suspend fun addReadingTime(chapterId: String, additionalTime: Long)
    
    @Delete
    suspend fun deleteProgress(progress: ReadingProgressEntity)
    
    @Query("DELETE FROM reading_progress WHERE chapterId = :chapterId")
    suspend fun deleteProgressForChapter(chapterId: String)
    
    @Query("DELETE FROM reading_progress WHERE mangaId = :mangaId")
    suspend fun deleteProgressForManga(mangaId: String)
    
    @Query("SELECT AVG(progressPercent) FROM reading_progress WHERE mangaId = :mangaId")
    suspend fun getAverageProgressForManga(mangaId: String): Float?
    
    @Query("SELECT SUM(readingTime) FROM reading_progress WHERE mangaId = :mangaId")
    suspend fun getTotalReadingTimeForManga(mangaId: String): Long?
}
