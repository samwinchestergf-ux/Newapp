package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MusicLibraryScreen() {
    val sections = listOf("Todos", "Artistas", "Álbuns", "Músicas", "Géneros", "Playlists")
    val recentAlbums = listOf(
        "Future Nostalgia" to "Dua Lipa",
        "÷ (Divide)" to "Ed Sheeran",
        "Random Access Memories" to "Daft Punk",
        "1989" to "Taylor Swift",
        "The Dark Side of the Moon" to "Pink Floyd"
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Text("Música", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        Text("A tua biblioteca de música", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))

        LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
            item {
                Text("Álbuns Recentes", color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    recentAlbums.take(4).forEach { (album, artist) ->
                        Column(modifier = Modifier.width(110.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .background(Color(0xFF1A1A22), RoundedCornerShape(8.dp))
                            )
                            Text(album, color = Color.White, fontSize = 12.sp, maxLines = 1)
                            Text(artist, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                sections.forEach { section ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                when (section) {
                                    "Artistas" -> Icons.Default.Person
                                    "Álbuns" -> Icons.Default.Album
                                    "Músicas" -> Icons.Default.MusicNote
                                    "Géneros" -> Icons.Default.BarChart
                                    "Playlists" -> Icons.Default.PlaylistPlay
                                    else -> Icons.Default.MusicNote
                                },
                                null,
                                tint = Color(0xFF7C4DFF)
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(section, color = Color.White, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun SettingsDetailScreen(
    accentColor: Long = 0xFF7C4DFF,
    onAccentColorChange: (Long) -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val items = listOf(
        "Geral" to "Idioma, região, arranque e comportamento",
        "Aparência" to "Tema, cor de destaque, fundos e interface",
        "Fontes e Servidores" to "Jellyfin, Emby e outras fontes de media",
        "IPTV" to "Listas M3U, Xtream Codes, EPG e gravação",
        "Leitor" to "Reprodução, legendas, áudio e aceleração",
        "Gravações" to "Pasta, qualidade, formato e agendamento",
        "Bibliotecas" to "Atualização, sincronização e manutenção",
        "Utilizadores e Perfis" to "Gestão de perfis, controlo parental e acesso",
        "Notificações" to "Alertas, atualizações e atividades",
        "Avançado" to "Rede, desempenho, logs e opções técnicas",
        "Sobre" to "Versão, novidades, créditos e licença"
    )
    val colors = listOf(
        0xFF7C4DFF, 0xFF4F8DFF, 0xFF20A878, 0xFFFF9F43,
        0xFFE45B78, 0xFF00A6A6, 0xFFB58B5A, 0xFFE0E0E0
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Text("Definições", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        Text("Personaliza o Artemis ao teu estilo.", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))
        LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Cor de destaque", color = Color.White, fontWeight = FontWeight.Medium)
                        Text("Escolhe a cor usada nos controlos e indicadores.", color = Color.Gray, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        colors.chunked(4).forEach { colorRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                colorRow.forEach { value ->
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(Color(value), RoundedCornerShape(50))
                                            .clickable { onAccentColorChange(value) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (accentColor == value) {
                                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            items(items.size) { index ->
                val (title, subtitle) = items[index]
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, color = Color.White, fontWeight = FontWeight.Medium)
                            Text(subtitle, color = Color.Gray, fontSize = 13.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                    }
                }
            }
            item {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Terminar Sessão") }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
