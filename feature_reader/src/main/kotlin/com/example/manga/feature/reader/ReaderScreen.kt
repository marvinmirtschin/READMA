package com.example.manga.feature.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    chapterId: String,
    viewModel: ReaderViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToChapter: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    
    LaunchedEffect(chapterId) {
        viewModel.loadChapter(chapterId)
    }
    
    // Track scroll position for reading progress
    LaunchedEffect(listState.firstVisibleItemIndex) {
        viewModel.updateReadingProgress(listState.firstVisibleItemIndex)
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${uiState.error}")
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            uiState.pages.isNotEmpty() -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    itemsIndexed(uiState.pages) { index, pageUrl ->
                        ZoomablePage(
                            pageUrl = pageUrl,
                            pageNumber = index + 1,
                            totalPages = uiState.pages.size
                        )
                    }
                    
                    // End card
                    item {
                        ChapterEndCard(
                            chapterTitle = uiState.chapterTitle,
                            hasNextChapter = uiState.hasNextChapter,
                            hasPreviousChapter = uiState.hasPreviousChapter,
                            onNextChapter = { uiState.nextChapterId?.let(onNavigateToChapter) },
                            onPreviousChapter = { uiState.previousChapterId?.let(onNavigateToChapter) },
                            onBackToChapterList = onNavigateBack
                        )
                    }
                }
            }
        }
        
        // Top app bar (overlay)
        TopAppBar(
            title = { 
                Text(
                    text = uiState.chapterTitle.ifEmpty { "Reader" },
                    color = Color.White
                ) 
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black.copy(alpha = 0.7f)
            )
        )
    }
}

@Composable
private fun ZoomablePage(
    pageUrl: String,
    pageNumber: Int,
    totalPages: Int
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.5f, 5f)
        
        val maxOffsetX = (scale - 1) * 300
        val maxOffsetY = (scale - 1) * 400
        
        offset = Offset(
            x = (offset.x + panChange.x).coerceIn(-maxOffsetX, maxOffsetX),
            y = (offset.y + panChange.y).coerceIn(-maxOffsetY, maxOffsetY)
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        // Page number indicator
        Text(
            text = "$pageNumber / $totalPages",
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp)
        )
        
        // Zoomable image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(pageUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Page $pageNumber",
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .transformable(transformableState),
            contentScale = ContentScale.FitWidth
        )
    }
}

@Composable
private fun ChapterEndCard(
    chapterTitle: String,
    hasNextChapter: Boolean,
    hasPreviousChapter: Boolean,
    onNextChapter: () -> Unit,
    onPreviousChapter: () -> Unit,
    onBackToChapterList: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Chapter End",
                style = MaterialTheme.typography.headlineSmall
            )
            
            Text(
                text = chapterTitle,
                style = MaterialTheme.typography.bodyLarge
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasPreviousChapter) {
                    Button(
                        onClick = onPreviousChapter,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Previous")
                    }
                }
                
                if (hasNextChapter) {
                    Button(
                        onClick = onNextChapter,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.SkipNext, contentDescription = null)
                    }
                }
            }
            
            OutlinedButton(
                onClick = onBackToChapterList,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Chapter List")
            }
        }
    }
}

@Preview
@Composable
private fun ReaderScreenPreview() {
    MaterialTheme {
        ReaderScreen(chapterId = "sample_chapter")
    }
}
