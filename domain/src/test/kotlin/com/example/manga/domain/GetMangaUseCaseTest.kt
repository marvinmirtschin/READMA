package com.example.manga.domain

import com.example.manga.core.Result
import com.example.manga.data.entities.*
import com.example.manga.data.repository.MangaRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class GetMangaUseCaseTest {
    
    private val mangaRepository = mockk<MangaRepository>()
    private lateinit var useCase: GetMangaUseCase
    
    @BeforeEach
    fun setUp() {
        useCase = GetMangaUseCase(mangaRepository)
    }
    
    @Test
    fun `getAllManga returns manga list from repository`() = runTest {
        val sampleManga = listOf(
            Manga(
                id = "1",
                sourceId = "test",
                title = "Test Manga",
                author = "Test Author",
                description = "Test Description",
                coverUrl = "test.jpg",
                status = MangaStatus.ONGOING,
                genres = listOf("Action"),
                alternativeTitles = emptyList(),
                lastUpdateTime = System.currentTimeMillis(),
                addedToLibraryTime = null,
                isFavorite = false,
                totalChapters = 10,
                readChapters = 0
            )
        )
        
        every { mangaRepository.getAllManga() } returns flowOf(sampleManga)
        
        val result = useCase.getAllManga().first()
        assertEquals(1, result.size)
        assertEquals("Test Manga", result.first().title)
    }
    
    @Test
    fun `getMangaById returns success when manga exists`() = runTest {
        val manga = Manga(
            id = "1",
            sourceId = "test",
            title = "Test Manga",
            author = "Test Author",
            description = "Test Description",
            coverUrl = "test.jpg",
            status = MangaStatus.ONGOING,
            genres = listOf("Action"),
            alternativeTitles = emptyList(),
            lastUpdateTime = System.currentTimeMillis(),
            addedToLibraryTime = null,
            isFavorite = false,
            totalChapters = 10,
            readChapters = 0
        )
        
        coEvery { mangaRepository.getMangaById("1") } returns Result.Success(manga)
        
        val result = useCase.getMangaById("1")
        assertTrue(result is Result.Success)
        assertEquals("Test Manga", (result as Result.Success).data.title)
    }
    
    @Test
    fun `getMangaById returns failure when manga not found`() = runTest {
        coEvery { mangaRepository.getMangaById("999") } returns Result.Failure(Exception("Not found"))
        
        val result = useCase.getMangaById("999")
        assertTrue(result is Result.Failure)
    }
}
