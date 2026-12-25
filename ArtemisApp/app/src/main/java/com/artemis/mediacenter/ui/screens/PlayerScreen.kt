package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext

@Composable
fun PlayerScreen(
    title: String = "Reprodução",
    streamUrl: String = "",
    isLive: Boolean = false
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentUrl by remember { mutableStateOf(streamUrl) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    errorMessage = "Erro: ${error.errorCodeName}\n${error.message}\nURL: $currentUrl"
                }
            })
            if (streamUrl.isNotBlank()) {
                setMediaItem(MediaItem.fromUri(streamUrl))
                prepare()
                playWhenReady = true
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (streamUrl.isNotBlank()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sem stream disponível", color = Color.White.copy(alpha = 0.5f))
                    errorMessage?.let { 
                        Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }

        // Error overlay
        errorMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(16.dp)
            ) {
                Column {
                    Text("Erro de Reprodução", color = Color.Red, fontWeight = FontWeight.Bold)
                    Text(msg, color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("URL: $currentUrl", color = Color.Gray, fontSize = 10.sp)
                }
            }
        }

        // Top OSD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 16.sp)
                if (isLive) Text("LIVE", color = Color.Red, fontSize = 12.sp)
            }
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(16.dp)
        ) {
            if (!isLive && streamUrl.isNotBlank()) {
                val progress = if (player.duration > 0) player.currentPosition.toFloat() / player.duration else 0f
                Slider(
                    value = progress,
                    onValueChange = { player.seekTo((it * player.duration).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF7C4DFF), activeTrackColor = Color(0xFF7C4DFF))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { player.seekBack() }) { Icon(Icons.Default.Replay10, null, tint = Color.White) }
                IconButton(onClick = { player.seekToPrevious() }) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White) }
                FloatingActionButton(
                    onClick = {
                        if (player.isPlaying) player.pause() else player.play()
                        isPlaying = player.isPlaying
                    },
                    containerColor = Color(0xFF7C4DFF),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White)
                }
                IconButton(onClick = { player.seekToNext() }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
                IconButton(onClick = { player.seekForward() }) { Icon(Icons.Default.Forward10, null, tint = Color.White) }
            }
        }
    }
}
