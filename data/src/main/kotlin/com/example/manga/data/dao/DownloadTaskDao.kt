package com.example.manga.data.dao

import androidx.room.*
import com.example.manga.data.entities.DownloadTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadTaskDao {
    
    @Query("SELECT * FROM download_tasks ORDER BY priority DESC, createdTime ASC")
    fun getAllDownloadTasks(): Flow<List<DownloadTaskEntity>>
    
    @Query("SELECT * FROM download_tasks WHERE status = :status ORDER BY priority DESC, createdTime ASC")
    fun getTasksByStatus(status: String): Flow<List<DownloadTaskEntity>>
    
    @Query("SELECT * FROM download_tasks WHERE status IN ('pending', 'downloading') ORDER BY priority DESC, createdTime ASC")
    fun getActiveDownloadTasks(): Flow<List<DownloadTaskEntity>>
    
    @Query("SELECT * FROM download_tasks WHERE mangaId = :mangaId ORDER BY createdTime ASC")
    fun getTasksForManga(mangaId: String): Flow<List<DownloadTaskEntity>>
    
    @Query("SELECT * FROM download_tasks WHERE chapterId = :chapterId")
    suspend fun getTaskForChapter(chapterId: String): DownloadTaskEntity?
    
    @Query("SELECT * FROM download_tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): DownloadTaskEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DownloadTaskEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DownloadTaskEntity>)
    
    @Update
    suspend fun updateTask(task: DownloadTaskEntity)
    
    @Query("UPDATE download_tasks SET status = :status, startedTime = :timestamp WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: String, status: String, timestamp: Long?)
    
    @Query("UPDATE download_tasks SET progress = :progress, downloadedPages = :downloadedPages WHERE id = :taskId")
    suspend fun updateTaskProgress(taskId: String, progress: Int, downloadedPages: Int)
    
    @Query("UPDATE download_tasks SET status = 'completed', progress = 100, completedTime = :timestamp, downloadPath = :downloadPath WHERE id = :taskId")
    suspend fun markTaskCompleted(taskId: String, timestamp: Long, downloadPath: String)
    
    @Query("UPDATE download_tasks SET status = 'failed', errorMessage = :errorMessage, retryCount = retryCount + 1 WHERE id = :taskId")
    suspend fun markTaskFailed(taskId: String, errorMessage: String)
    
    @Query("UPDATE download_tasks SET status = 'cancelled' WHERE id = :taskId")
    suspend fun cancelTask(taskId: String)
    
    @Query("UPDATE download_tasks SET status = 'cancelled' WHERE mangaId = :mangaId AND status IN ('pending', 'downloading')")
    suspend fun cancelTasksForManga(mangaId: String)
    
    @Query("UPDATE download_tasks SET status = 'cancelled' WHERE status IN ('pending', 'downloading')")
    suspend fun cancelAllActiveTasks()
    
    @Query("UPDATE download_tasks SET retryCount = 0 WHERE id = :taskId")
    suspend fun resetRetryCount(taskId: String)
    
    @Delete
    suspend fun deleteTask(task: DownloadTaskEntity)
    
    @Query("DELETE FROM download_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)
    
    @Query("DELETE FROM download_tasks WHERE status = 'completed'")
    suspend fun deleteCompletedTasks()
    
    @Query("DELETE FROM download_tasks WHERE status IN ('failed', 'cancelled')")
    suspend fun deleteFailedAndCancelledTasks()
    
    @Query("SELECT COUNT(*) FROM download_tasks WHERE status = 'pending'")
    suspend fun getPendingTaskCount(): Int
    
    @Query("SELECT COUNT(*) FROM download_tasks WHERE status = 'downloading'")
    suspend fun getActiveDownloadCount(): Int
}
