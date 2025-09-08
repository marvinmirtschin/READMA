package com.example.manga

import com.example.manga.data.repository.InMemoryMangaRepository
import com.example.manga.domain.GetMangaUseCase
import com.example.manga.sources.ExampleSourceStub
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Test to verify the project structure and module integration.
 */
class ProjectStructureTest {
    
    @Test
    fun `project modules can be instantiated`() = runTest {
        // Test that core modules can be created
        val repository = InMemoryMangaRepository()
        val useCase = GetMangaUseCase(repository)
        val source = ExampleSourceStub()
        
        // Test that they work together
        val mangaList = useCase.getAllManga().first()
        assertTrue(mangaList.isNotEmpty())
        
        val searchResult = source.search("Attack").getOrNull()
        assertNotNull(searchResult)
        assertTrue(searchResult!!.isNotEmpty())
    }
}
