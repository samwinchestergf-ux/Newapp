package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MusicPlayerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Música", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1A1A22)),
            contentAlignment = Alignment.Center
        ) {
            Text("Album Art", color = Color.Gray)
        }

        Spacer(Modifier.height(24.dp))
        Text("Levitating", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Dua Lipa · Future Nostalgia", color = Color.Gray)

        Spacer(Modifier.height(24.dp))
        Slider(value = 0.3f, onValueChange = {}, colors = SliderDefaults.colors(activeTrackColor = Color(0xFF7C4DFF)))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("01:24", color = Color.White, fontSize = 12.sp)
            Text("03:48", color = Color.White, fontSize = 12.sp)
        }

        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Shuffle, null, tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
            FloatingActionButton(onClick = {}, containerColor = Color(0xFF7C4DFF)) {
                Icon(Icons.Default.Pause, null, tint = Color.White)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
            IconButton(onClick = {}) { Icon(Icons.Default.Repeat, null, tint = Color.White) }
        }
    }
}

@Composable
fun LiveTvScreen() {
    val channels = listOf(
        "RTP 1 HD" to "Jornal da Tarde",
        "RTP 2 HD" to "Sociedade Civil",
        "SIC HD" to "Primeiro Jornal",
        "TVI HD" to "A Dois",
        "SIC Notícias HD" to "Edição da Tarde"
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Text(
            "TV em direto",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
        Text("23 de 17166 canais", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp))

        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(channels.size) { index ->
                val (channel, program) = channels[index]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF7C4DFF)))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(channel, color = Color.White, fontWeight = FontWeight.Medium)
                            Text(program, color = Color.Gray, fontSize = 13.sp)
                            LinearProgressIndicator(
                                progress = { 0.6f },
                                color = Color(0xFF7C4DFF),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
