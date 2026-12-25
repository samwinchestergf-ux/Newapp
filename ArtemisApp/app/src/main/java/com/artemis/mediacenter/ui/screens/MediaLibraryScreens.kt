package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SeriesEpisodesScreen(seriesTitle: String = "The Good Daughter") {
    val episodes = listOf(
        "1. What Happened in New York" to "45 min",
        "2. The Next Chapter" to "42 min",
        "3. Between Sisters" to "44 min",
        "4. Secrets Revealed" to "47 min",
        "5. The Confrontation" to "51 min"
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0D0D12))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(seriesTitle, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("2026 · Série · Portugal", color = Color.Gray, fontSize = 13.sp)
            }
        }

        Text(
            "Sisters Charlotte and Samantha Quinn have spent the last 28 years trying to piece together the mystery surrounding their mother's disappearance...",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Text("Ler descrição completa", color = Color(0xFF7C4DFF), modifier = Modifier.padding(16.dp))

        Text("Temporada 1", color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

        LazyColumn {
            items(episodes.size) { index ->
                val (title, duration) = episodes[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontSize = 15.sp)
                        Text(duration, color = Color.Gray, fontSize = 12.sp)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun AudiobookPlayerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Audiolivros", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1A1A22)),
            contentAlignment = Alignment.Center
        ) {
            Text("O Hobbit", color = Color.White)
        }

        Spacer(Modifier.height(16.dp))
        Text("O Hobbit", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("J. R. R. Tolkien", color = Color.Gray)
        Text("Capítulo 5 – Riddles in the Dark", color = Color(0xFF7C4DFF), fontSize = 14.sp)

        Spacer(Modifier.height(24.dp))
        Slider(value = 0.35f, onValueChange = {}, colors = SliderDefaults.colors(activeTrackColor = Color(0xFF7C4DFF)))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("12:36", color = Color.White, fontSize = 12.sp)
            Text("36:58", color = Color.White, fontSize = 12.sp)
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.Replay30, null, tint = Color.White) }
            FloatingActionButton(onClick = {}, containerColor = Color(0xFF7C4DFF)) {
                Icon(Icons.Default.Pause, null, tint = Color.White)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Forward30, null, tint = Color.White) }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            TextButton(onClick = {}) { Text("1.0x", color = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Default.Timer, null, tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Default.Bookmark, null, tint = Color.White) }
        }
    }
}

@Composable
fun BookReaderScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Livros", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Row {
                IconButton(onClick = {}) { Icon(Icons.Default.FormatSize, null, tint = Color.White) }
                IconButton(onClick = {}) { Icon(Icons.Default.Menu, null, tint = Color.White) }
                IconButton(onClick = {}) { Icon(Icons.Default.Bookmark, null, tint = Color.White) }
            }
        }

        Row(modifier = Modifier.padding(vertical = 16.dp)) {
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFD4A574))
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Duna", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Frank Herbert", color = Color.Gray)
            }
        }

        Text("Capítulo 1", color = Color.White, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 12.dp))

        Text(
            "Num futuro distante, o planeta Duna, também conhecido como Arrakis, era o mundo mais valioso do Império. A sua areia escaldante escondia a especiaria melange, um recurso raro que conferia longevidade, aguçava a mente e tornava possível a viagem espacial.",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 16.sp,
            lineHeight = 26.sp
        )

        Spacer(Modifier.weight(1f))

        LinearProgressIndicator(
            progress = { 0.03f },
            color = Color(0xFF7C4DFF),
            modifier = Modifier.fillMaxWidth()
        )
        Text("Capítulo 1 de 34  ·  3%", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
