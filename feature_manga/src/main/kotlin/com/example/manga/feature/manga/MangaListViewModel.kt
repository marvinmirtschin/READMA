package com.example.manga.feature.manga

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manga.core.Result
import com.example.manga.data.entities.Manga
import com.example.manga.domain.GetMangaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MangaListUiState(
    val mangaList: List<Manga> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isGridView: Boolean = false
)

@HiltViewModel
class MangaListViewModel @Inject constructor(
    private val getMangaUseCase: GetMangaUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MangaListUiState())
    val uiState: StateFlow<MangaListUiState> = _uiState.asStateFlow()
    
    init {
        loadManga()
    }
    
    private fun loadManga() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            getMangaUseCase.getAllManga()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Unknown error"
                    )
                }
                .collect { mangaList ->
                    _uiState.value = _uiState.value.copy(
                        mangaList = mangaList,
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun refresh() {
        loadManga()
    }
    
    fun toggleViewMode() {
        _uiState.value = _uiState.value.copy(
            isGridView = !_uiState.value.isGridView
        )
    }
}
