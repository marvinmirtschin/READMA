package com.example.manga.data

import com.example.manga.data.repository.InMemoryMangaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class InMemoryRepositoryTest {
    
    private val repository = InMemoryMangaRepository()
    
    @Test
    fun `repository provides sample manga`() = runTest {
        val mangaList = repository.getAllManga().first()
        assertTrue(mangaList.isNotEmpty())
        assertEquals(5, mangaList.size)
    }
    
    @Test
    fun `can add manga to favorites`() = runTest {
        val mangaList = repository.getAllManga().first()
        val firstManga = mangaList.first { !it.isFavorite }
        
        repository.addToFavorites(firstManga.id)
        
        val updatedManga = repository.getMangaById(firstManga.id)
        assertTrue(updatedManga.getOrNull()?.isFavorite == true)
    }
    
    @Test
    fun `can search manga by title`() = runTest {
        val searchResults = repository.searchManga("Attack").first()
        assertTrue(searchResults.any { it.title.contains("Attack") })
    }
    
    @Test
    fun `favorite count updates correctly`() = runTest {
        val initialCount = repository.getFavoriteCount().getOrNull() ?: 0
        val mangaList = repository.getAllManga().first()
        val nonFavoriteManga = mangaList.first { !it.isFavorite }
        
        repository.addToFavorites(nonFavoriteManga.id)
        
        val newCount = repository.getFavoriteCount().getOrNull() ?: 0
        assertEquals(initialCount + 1, newCount)
    }
}
