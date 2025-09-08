package com.example.manga.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.manga.data.dao.*
import com.example.manga.data.entities.*
import android.content.Context

@Database(
    entities = [
        MangaEntity::class,
        ChapterEntity::class,
        ReadingProgressEntity::class,
        DownloadTaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun mangaDao(): MangaDao
    abstract fun chapterDao(): ChapterDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    
    companion object {
        const val DATABASE_NAME = "manga_reader_database"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2) // Example for future migrations
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        // Example migration for future schema changes
        // TODO: Update migration logic when schema changes are needed
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Migration logic will be added here when needed
                // Example:
                // database.execSQL("ALTER TABLE manga ADD COLUMN new_column TEXT")
            }
        }
        
        /**
         * Clears the database instance. Used primarily for testing.
         */
        fun clearInstance() {
            INSTANCE = null
        }
    }
}
