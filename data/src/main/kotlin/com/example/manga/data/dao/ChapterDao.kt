package com.example.manga.data.dao

import androidx.room.*
import com.example.manga.data.entities.ChapterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    
    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId ORDER BY chapterNumber ASC")
    fun getChaptersForManga(mangaId: String): Flow<List<ChapterEntity>>
    
    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId AND isDownloaded = 1 ORDER BY chapterNumber ASC")
    fun getDownloadedChaptersForManga(mangaId: String): Flow<List<ChapterEntity>>
    
    @Query("SELECT * FROM chapters WHERE id = :chapterId")
    suspend fun getChapterById(chapterId: String): ChapterEntity?
    
    @Query("SELECT * FROM chapters WHERE mangaId = :mangaId AND chapterNumber = :chapterNumber")
    suspend fun getChapterByNumber(mangaId: String, chapterNumber: Float): ChapterEntity?
    
    @Query("SELECT * FROM chapters WHERE isNew = 1 ORDER BY uploadDate DESC")
    fun getNewChapters(): Flow<List<ChapterEntity>>
    
    @Query("SELECT * FROM chapters WHERE isBookmarked = 1 ORDER BY lastReadTime DESC")
    fun getBookmarkedChapters(): Flow<List<ChapterEntity>>
    
    @Query("SELECT * FROM chapters WHERE lastReadTime IS NOT NULL ORDER BY lastReadTime DESC LIMIT :limit")
    fun getRecentlyReadChapters(limit: Int = 20): Flow<List<ChapterEntity>>
    
    @Query("UPDATE chapters SET isRead = :isRead, lastReadTime = :timestamp WHERE id = :chapterId")
    suspend fun updateReadStatus(chapterId: String, isRead: Boolean, timestamp: Long?)
    
    @Query("UPDATE chapters SET isBookmarked = :isBookmarked WHERE id = :chapterId")
    suspend fun updateBookmarkStatus(chapterId: String, isBookmarked: Boolean)
    
    @Query("UPDATE chapters SET isNew = 0 WHERE mangaId = :mangaId")
    suspend fun markChaptersAsOld(mangaId: String)
    
    @Query("UPDATE chapters SET isDownloaded = :isDownloaded, downloadPath = :downloadPath WHERE id = :chapterId")
    suspend fun updateDownloadStatus(chapterId: String, isDownloaded: Boolean, downloadPath: String?)
    
    @Query("UPDATE chapters SET pageCount = :pageCount WHERE id = :chapterId")
    suspend fun updatePageCount(chapterId: String, pageCount: Int)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<ChapterEntity>)
    
    @Update
    suspend fun updateChapter(chapter: ChapterEntity)
    
    @Delete
    suspend fun deleteChapter(chapter: ChapterEntity)
    
    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteChapterById(chapterId: String)
    
    @Query("DELETE FROM chapters WHERE mangaId = :mangaId")
    suspend fun deleteChaptersForManga(mangaId: String)
    
    @Query("SELECT COUNT(*) FROM chapters WHERE mangaId = :mangaId")
    suspend fun getChapterCountForManga(mangaId: String): Int
    
    @Query("SELECT COUNT(*) FROM chapters WHERE mangaId = :mangaId AND isRead = 1")
    suspend fun getReadChapterCountForManga(mangaId: String): Int
    
    @Query("SELECT COUNT(*) FROM chapters WHERE isNew = 1")
    suspend fun getNewChapterCount(): Int
}
