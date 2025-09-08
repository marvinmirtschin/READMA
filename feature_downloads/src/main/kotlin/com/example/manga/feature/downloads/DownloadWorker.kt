package com.example.manga.feature.downloads

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.manga.data.repository.DownloadRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val downloadRepository: DownloadRepository
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        const val WORK_NAME = "DownloadWorker"
        const val KEY_CHAPTER_ID = "chapter_id"
        const val KEY_MANGA_ID = "manga_id"
        
        /**
         * Creates work request for downloading a chapter.
         */
        fun createWorkRequest(
            chapterId: String,
            mangaId: String,
            wifiOnly: Boolean = true
        ): OneTimeWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
                )
                .setRequiresBatteryNotLow(true)
                .build()
            
            val inputData = Data.Builder()
                .putString(KEY_CHAPTER_ID, chapterId)
                .putString(KEY_MANGA_ID, mangaId)
                .build()
            
            return OneTimeWorkRequestBuilder<DownloadWorker>()
                .setConstraints(constraints)
                .setInputData(inputData)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()
        }
    }
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val chapterId = inputData.getString(KEY_CHAPTER_ID)
        val mangaId = inputData.getString(KEY_MANGA_ID)
        
        if (chapterId == null || mangaId == null) {
            return@withContext Result.failure()
        }
        
        try {
            // TODO: Implement actual download logic
            // 1. Get chapter pages from source
            // 2. Download each page image
            // 3. Compress images to WebP/AVIF
            // 4. Create CBZ archive
            // 5. Update download task progress
            // 6. Mark chapter as downloaded in database
            
            setProgress(
                Data.Builder()
                    .putInt("progress", 0)
                    .putString("status", "Starting download")
                    .build()
            )
            
            // Simulate download progress
            for (progress in 1..100 step 10) {
                setProgress(
                    Data.Builder()
                        .putInt("progress", progress)
                        .putString("status", "Downloading page ${progress / 10}")
                        .build()
                )
                
                // Simulate work
                kotlinx.coroutines.delay(100)
                
                if (isStopped) {
                    return@withContext Result.failure()
                }
            }
            
            // TODO: Complete download process
            // - Save CBZ file to app storage
            // - Update database with download path
            // - Mark download task as completed
            
            Result.success()
        } catch (e: Exception) {
            // TODO: Update download task as failed
            Result.failure(
                Data.Builder()
                    .putString("error", e.message ?: "Unknown error")
                    .build()
            )
        }
    }
}

/**
 * Manager for handling download operations.
 */
class DownloadManager @AssistedInject constructor(
    private val context: Context,
    private val workManager: WorkManager,
    private val downloadRepository: DownloadRepository
) {
    
    /**
     * Starts downloading a chapter.
     */
    fun downloadChapter(
        chapterId: String,
        mangaId: String,
        wifiOnly: Boolean = true
    ) {
        val workRequest = DownloadWorker.createWorkRequest(chapterId, mangaId, wifiOnly)
        
        workManager.enqueueUniqueWork(
            "download_$chapterId",
            ExistingWorkPolicy.KEEP,
            workRequest
        )
    }
    
    /**
     * Cancels download for a specific chapter.
     */
    fun cancelDownload(chapterId: String) {
        workManager.cancelUniqueWork("download_$chapterId")
    }
    
    /**
     * Cancels all downloads.
     */
    fun cancelAllDownloads() {
        workManager.cancelAllWorkByTag(DownloadWorker.WORK_NAME)
    }
    
    /**
     * Gets download progress for a specific chapter.
     */
    fun getDownloadProgress(chapterId: String) = 
        workManager.getWorkInfosForUniqueWorkLiveData("download_$chapterId")
}
