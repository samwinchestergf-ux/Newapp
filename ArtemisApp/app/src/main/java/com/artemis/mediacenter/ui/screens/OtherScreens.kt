package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.artemis.mediacenter.data.api.MediaServerClient
import org.jellyfin.sdk.model.api.BaseItemDto
import kotlinx.coroutines.launch

@Composable
fun MediaScreen(
    serverUrl: String = "",
    accessToken: String = "",
    client: MediaServerClient? = null,
    onItemClick: (BaseItemDto) -> Unit = {},
    onPlayItem: (BaseItemDto) -> Unit = {}
) {
    var libraries by remember { mutableStateOf<List<BaseItemDto>>(emptyList()) }
    var selectedLibrary by remember { mutableStateOf<BaseItemDto?>(null) }
    var libraryItems by remember { mutableStateOf<List<BaseItemDto>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(serverUrl, accessToken, client) {
        if (client != null && serverUrl.isNotBlank() && accessToken.isNotBlank()) {
            loading = true
            libraries = client.getLibraries(serverUrl, accessToken)
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedLibrary != null) {
                IconButton(onClick = { selectedLibrary = null; libraryItems = emptyList() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
            }
            Column(Modifier.weight(1f)) {
                Text(selectedLibrary?.name ?: "Media", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(
                    if (selectedLibrary == null) "As tuas bibliotecas do servidor" else "${libraryItems.size} elementos",
                    color = Color.Gray
                )
            }
            if (selectedLibrary != null) {
                IconButton(onClick = { selectedLibrary?.let(onItemClick) }) {
                    Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else if (selectedLibrary == null) {
            if (libraries.isEmpty()) {
                Text(
                    if (client == null) "Liga um servidor Jellyfin ou Emby para carregar as bibliotecas."
                    else "Não foram encontradas bibliotecas neste servidor.",
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(libraries) { library ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                val id = library.id
                                if (id != null && client != null) {
                                    selectedLibrary = library
                                    loading = true
                                    scope.launch {
                                        libraryItems = client.getLibraryItems(serverUrl, accessToken, id)
                                        loading = false
                                    }
                                }
                            }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                when (library.collectionType?.toString()?.lowercase()) {
                                    "movies" -> Icons.Default.Movie
                                    "tvshows" -> Icons.Default.Tv
                                    "music" -> Icons.Default.MusicNote
                                    "books" -> Icons.Default.MenuBook
                                    else -> Icons.Default.VideoLibrary
                                },
                                null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(library.name ?: "Biblioteca", color = Color.White)
                                Text(library.collectionType?.toString() ?: "Biblioteca de media", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    }
                }
            }
        } else {
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (libraryItems.isEmpty()) {
                Text("Esta biblioteca não contém elementos ou não foi possível carregá-los.", color = Color.Gray, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    items(libraryItems) { item ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onItemClick(item) }.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name ?: "Sem título", color = Color.White)
                                Text(item.productionYear?.toString() ?: item.type?.toString().orEmpty(), color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onPlayItem(item) }) {
                                Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    }
                }
            }
        }
    }
}

@Composable
fun TvScreen() {
    LiveTvScreen()
}

@Composable
fun SettingsScreen() {
    SettingsDetailScreen()
}
