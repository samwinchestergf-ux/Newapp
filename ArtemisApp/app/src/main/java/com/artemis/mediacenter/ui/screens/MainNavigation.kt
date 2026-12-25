package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.artemis.mediacenter.data.api.MediaServerClient
import org.jellyfin.sdk.model.api.BaseItemDto
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun MainNavigation(
    serverUrl: String = "",
    accessToken: String = "",
    client: MediaServerClient? = null,
    accentColor: Long = 0xFF7C4DFF,
    onAccentColorChange: (Long) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val navController = rememberNavController()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedItem by remember { mutableStateOf<BaseItemDto?>(null) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf("home", "media", "tv", "settings")

    fun openDetail(item: BaseItemDto) {
        selectedItem = item
        navController.navigate("details")
    }
    fun playItem(item: BaseItemDto) {
        val id = item.id?.toString() ?: return
        val stream = client?.buildStreamUrl(serverUrl, accessToken, id) ?: return
        val title = URLEncoder.encode(item.name ?: "Reprodução", StandardCharsets.UTF_8.toString())
        val url = URLEncoder.encode(stream, StandardCharsets.UTF_8.toString())
        navController.navigate("player/$title/$url")
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .border(1.dp, Color(0xFFB39DDB).copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp)),
                    color = Color(0xD916161D),
                    tonalElevation = 0.dp,
                    shadowElevation = 8.dp
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        val destinations = listOf(
                            Triple("Home", Icons.Default.Home, "home"),
                            Triple("Media", Icons.Default.Movie, "media"),
                            Triple("TV", Icons.Default.Tv, "tv"),
                            Triple("Mais", Icons.Default.MoreHoriz, "settings")
                        )
                        destinations.forEachIndexed { index, entry ->
                            NavigationBarItem(
                                selected = currentRoute == entry.third || (currentRoute == null && selectedTab == index),
                                onClick = {
                                    selectedTab = index
                                    navController.navigate(entry.third) {
                                        popUpTo("home") { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                icon = { Icon(entry.second, contentDescription = entry.first) },
                                label = { Text(entry.first) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFB39DDB),
                                    selectedTextColor = Color(0xFFB39DDB),
                                    indicatorColor = Color(0x337C4DFF),
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(
                    serverUrl = serverUrl,
                    accessToken = accessToken,
                    client = client,
                    onSearch = { navController.navigate("search") },
                    onPlayItem = ::playItem,
                    onItemClick = ::openDetail
                )
            }
            composable("media") {
                MediaScreen(
                    serverUrl = serverUrl,
                    accessToken = accessToken,
                    client = client,
                    onItemClick = ::openDetail,
                    onPlayItem = ::playItem
                )
            }
            composable("search") {
                SearchScreen(
                    serverUrl = serverUrl,
                    accessToken = accessToken,
                    client = client,
                    onBack = { navController.popBackStack() },
                    onItemClick = ::openDetail
                )
            }
            composable("details") {
                selectedItem?.let { item ->
                    MovieDetailScreen(
                        item = item,
                        serverUrl = serverUrl,
                        accessToken = accessToken,
                        client = client,
                        onBack = { navController.popBackStack() },
                        onPlay = { playItem(item) }
                    )
                }
            }
            composable("tv") { LiveTvScreen() }
            composable("settings") {
                SettingsDetailScreen(
                    accentColor = accentColor,
                    onAccentColorChange = onAccentColorChange,
                    onLogout = onLogout
                )
            }
            composable(
                "player/{title}/{streamUrl}",
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType },
                    navArgument("streamUrl") { type = NavType.StringType }
                )
            ) { backStack ->
                PlayerScreen(
                    title = java.net.URLDecoder.decode(backStack.arguments?.getString("title") ?: "Reprodução", "UTF-8"),
                    streamUrl = java.net.URLDecoder.decode(backStack.arguments?.getString("streamUrl") ?: "", "UTF-8")
                )
            }
            composable("music") { MusicPlayerScreen() }
            composable("music_library") { MusicLibraryScreen() }
            composable("series") { SeriesEpisodesScreen() }
            composable("audiobook") { AudiobookPlayerScreen() }
            composable("book") { BookReaderScreen() }
        }
    }
}
