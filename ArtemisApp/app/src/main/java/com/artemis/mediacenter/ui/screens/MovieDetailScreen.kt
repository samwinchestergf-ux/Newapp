package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.artemis.mediacenter.data.api.MediaServerClient
import org.jellyfin.sdk.model.api.BaseItemDto
import kotlinx.coroutines.launch

@Composable
fun MovieDetailScreen(
    item: BaseItemDto? = null,
    serverUrl: String = "",
    accessToken: String = "",
    client: MediaServerClient? = null,
    onBack: () -> Unit = {},
    onPlay: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var favorite by remember(item) { mutableStateOf(item?.userData?.isFavorite == true) }
    var played by remember(item) { mutableStateOf(item?.userData?.played == true) }
    var busy by remember { mutableStateOf(false) }
    val title = item?.name ?: "Detalhes"

    Column(Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        listOfNotNull(item?.productionYear?.toString(), item?.type?.toString()).joinToString(" · "),
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlay,
                            enabled = item != null,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Reproduzir")
                        }
                        OutlinedButton(
                            onClick = {
                                val id = item?.id?.toString()
                                if (id != null && client != null) {
                                    val old = favorite
                                    favorite = !old
                                    busy = true
                                    scope.launch {
                                        client.toggleFavorite(serverUrl, accessToken, id, old)
                                        busy = false
                                    }
                                }
                            },
                            enabled = item?.id != null && !busy
                        ) {
                            Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (favorite) "Remover favorito" else "Favorito")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val id = item?.id?.toString()
                            if (id != null && client != null) {
                                val old = played
                                played = !old
                                busy = true
                                scope.launch {
                                    client.markPlayed(serverUrl, accessToken, id, old)
                                    busy = false
                                }
                            }
                        },
                        enabled = item?.id != null && !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(if (played) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (played) "Visto" else "Marcar como visto")
                    }
                    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
                    Spacer(Modifier.height(20.dp))
                    Text("Sobre", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        item?.overview?.takeIf { it.isNotBlank() } ?: "Não existe descrição disponível para este conteúdo.",
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(18.dp))
                    item?.genres?.takeIf { it.isNotEmpty() }?.let {
                        Text("Géneros: ${it.joinToString(", ")}", color = Color.Gray)
                    }
                    item?.communityRating?.let {
                        Text("Classificação: ${"%.1f".format(it)}", color = Color.Gray)
                    }
                }
            }
        }
    }
}
