package com.example.manga.data.dao

import androidx.room.*
import com.example.manga.data.entities.MangaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MangaDao {
    
    @Query("SELECT * FROM manga ORDER BY title ASC")
    fun getAllManga(): Flow<List<MangaEntity>>
    
    @Query("SELECT * FROM manga WHERE isFavorite = 1 ORDER BY addedToLibraryTime DESC")
    fun getFavoriteManga(): Flow<List<MangaEntity>>
    
    @Query("SELECT * FROM manga WHERE id = :mangaId")
    suspend fun getMangaById(mangaId: String): MangaEntity?
    
    @Query("SELECT * FROM manga WHERE sourceId = :sourceId AND id = :mangaId")
    suspend fun getMangaBySourceId(sourceId: String, mangaId: String): MangaEntity?
    
    @Query("SELECT * FROM manga WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchManga(query: String): Flow<List<MangaEntity>>
    
    @Query("UPDATE manga SET isFavorite = :isFavorite, addedToLibraryTime = :timestamp WHERE id = :mangaId")
    suspend fun updateFavoriteStatus(mangaId: String, isFavorite: Boolean, timestamp: Long?)
    
    @Query("UPDATE manga SET readChapters = :readChapters WHERE id = :mangaId")
    suspend fun updateReadChapters(mangaId: String, readChapters: Int)
    
    @Query("UPDATE manga SET totalChapters = :totalChapters, lastUpdateTime = :updateTime WHERE id = :mangaId")
    suspend fun updateChapterCounts(mangaId: String, totalChapters: Int, updateTime: Long)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManga(manga: MangaEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMangaList(mangaList: List<MangaEntity>)
    
    @Update
    suspend fun updateManga(manga: MangaEntity)
    
    @Delete
    suspend fun deleteManga(manga: MangaEntity)
    
    @Query("DELETE FROM manga WHERE id = :mangaId")
    suspend fun deleteMangaById(mangaId: String)
    
    @Query("SELECT COUNT(*) FROM manga WHERE isFavorite = 1")
    suspend fun getFavoriteCount(): Int
    
    @Query("SELECT COUNT(*) FROM manga")
    suspend fun getTotalMangaCount(): Int
}
