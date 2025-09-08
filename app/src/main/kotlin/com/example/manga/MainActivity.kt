package com.example.manga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.manga.ui.theme.MangaReaderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MangaReaderTheme {
                MangaReaderApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaReaderApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                NavigationDrawerContent(
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("Manga Reader") },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                // TODO: Open drawer programmatically
                            }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "search",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("search") {
                    SearchScreen()
                }
                composable("favorites") {
                    FavoritesScreen()
                }
                composable("downloads") {
                    DownloadsScreen()
                }
                composable("settings") {
                    SettingsScreen()
                }
                composable("manga_detail/{mangaId}") { backStackEntry ->
                    val mangaId = backStackEntry.arguments?.getString("mangaId") ?: ""
                    MangaDetailScreen(mangaId = mangaId)
                }
                composable("reader/{chapterId}") { backStackEntry ->
                    val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
                    ReaderScreen(chapterId = chapterId)
                }
            }
        }
    }
}

@Composable
fun NavigationDrawerContent(
    onNavigate: (String) -> Unit
) {
    val navigationItems = listOf(
        NavigationItem("search", stringResource(R.string.nav_search), Icons.Default.Search),
        NavigationItem("favorites", stringResource(R.string.nav_favorites), Icons.Default.Favorite),
        NavigationItem("downloads", stringResource(R.string.nav_downloads), Icons.Default.Download),
        NavigationItem("settings", stringResource(R.string.nav_settings), Icons.Default.Settings)
    )
    
    navigationItems.forEach { item ->
        NavigationDrawerItem(
            label = { Text(item.label) },
            icon = { Icon(item.icon, contentDescription = item.label) },
            selected = false, // TODO: Track current route
            onClick = { onNavigate(item.route) }
        )
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// Placeholder composables - these will be replaced by actual feature screens
@Composable
fun SearchScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Search Screen - Placeholder",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}

@Composable
fun FavoritesScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Favorites Screen - Placeholder",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}

@Composable
fun DownloadsScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Downloads Screen - Placeholder",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}

@Composable
fun SettingsScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Settings Screen - Placeholder",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}

@Composable
fun MangaDetailScreen(mangaId: String) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Manga Detail Screen - ID: $mangaId",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}

@Composable
fun ReaderScreen(chapterId: String) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Text(
            text = "Reader Screen - Chapter: $chapterId",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
    }
}
