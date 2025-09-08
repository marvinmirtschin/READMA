package com.example.manga.sources

import com.example.manga.core.Result
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class ExampleSourceStubTest {
    
    private lateinit var source: ExampleSourceStub
    
    @BeforeEach
    fun setUp() {
        source = ExampleSourceStub()
    }
    
    @Test
    fun `source has correct properties`() {
        assertEquals("example_source", source.id)
        assertEquals("Example Source", source.name)
        assertEquals("https://example.com", source.baseUrl)
        assertEquals("en", source.language)
        assertTrue(source.supportsSearch)
    }
    
    @Test
    fun `search returns filtered results`() = runTest {
        val result = source.search("Attack")
        
        assertTrue(result is Result.Success)
        val searchResults = (result as Result.Success).data
        assertTrue(searchResults.isNotEmpty())
        assertTrue(searchResults.any { it.title.contains("Attack") })
    }
    
    @Test
    fun `getManga returns manga details`() = runTest {
        val result = source.getManga("manga_1")
        
        assertTrue(result is Result.Success)
        val manga = (result as Result.Success).data
        assertEquals("Attack on Titan", manga.title)
        assertEquals("Hajime Isayama", manga.author)
    }
    
    @Test
    fun `getManga returns failure for unknown manga`() = runTest {
        val result = source.getManga("unknown_manga")
        
        assertTrue(result is Result.Failure)
        assertTrue((result as Result.Failure).exception is SourceException)
    }
    
    @Test
    fun `getChapters returns chapter list`() = runTest {
        val result = source.getChapters("manga_1")
        
        assertTrue(result is Result.Success)
        val chapters = (result as Result.Success).data
        assertTrue(chapters.isNotEmpty())
        assertEquals(10, chapters.size)
        assertEquals("Chapter 1", chapters.first().title)
    }
    
    @Test
    fun `getPages returns page URLs`() = runTest {
        val result = source.getPages("manga_1_chapter_1")
        
        assertTrue(result is Result.Success)
        val pages = (result as Result.Success).data
        assertEquals(5, pages.size)
        assertTrue(pages.all { it.startsWith("https://example.com") })
    }
    
    @Test
    fun `getPopularManga returns manga list`() = runTest {
        val result = source.getPopularManga()
        
        assertTrue(result is Result.Success)
        val popularManga = (result as Result.Success).data
        assertTrue(popularManga.isNotEmpty())
        assertTrue(popularManga.size <= 10)
    }
}
