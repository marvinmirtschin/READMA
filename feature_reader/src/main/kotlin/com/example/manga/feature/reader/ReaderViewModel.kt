package com.example.manga.feature.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manga.core.Result
import com.example.manga.domain.GetChaptersUseCase
import com.example.manga.sources.ExampleSourceStub
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderUiState(
    val pages: List<String> = emptyList(),
    val chapterTitle: String = "",
    val currentPageIndex: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasNextChapter: Boolean = false,
    val hasPreviousChapter: Boolean = false,
    val nextChapterId: String? = null,
    val previousChapterId: String? = null
)

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val getChaptersUseCase: GetChaptersUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()
    
    // TODO: Replace with proper source injection
    private val exampleSource = ExampleSourceStub()
    
    fun loadChapter(chapterId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Get chapter details
                val chapterResult = getChaptersUseCase.getChapterById(chapterId)
                if (chapterResult is Result.Failure) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = chapterResult.exception.message
                    )
                    return@launch
                }
                
                val chapter = (chapterResult as Result.Success).data
                
                // Get pages from source
                val pagesResult = exampleSource.getPages(chapterId)
                when (pagesResult) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            pages = pagesResult.data,
                            chapterTitle = chapter.title,
                            isLoading = false,
                            error = null,
                            hasNextChapter = true, // TODO: Implement proper next/previous logic
                            hasPreviousChapter = true,
                            nextChapterId = "next_chapter_stub",
                            previousChapterId = "previous_chapter_stub"
                        )
                    }
                    is Result.Failure -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = pagesResult.exception.message
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
    
    fun updateReadingProgress(pageIndex: Int) {
        _uiState.value = _uiState.value.copy(currentPageIndex = pageIndex)
        
        // TODO: Update reading progress in repository
        // This would track which page the user is currently viewing
    }
    
    fun retry() {
        // Reload current chapter
        val currentChapterId = "current_chapter" // TODO: Store current chapter ID
        loadChapter(currentChapterId)
    }
}
