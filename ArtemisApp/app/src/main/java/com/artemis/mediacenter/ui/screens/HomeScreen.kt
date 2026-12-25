package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.artemis.mediacenter.R
import com.artemis.mediacenter.data.api.MediaServerClient
import org.jellyfin.sdk.model.api.BaseItemDto

@Composable
fun HomeScreen(
    serverUrl: String = "",
    accessToken: String = "",
    client: MediaServerClient? = null,
    onSearch: () -> Unit = {},
    onPlayItem: (BaseItemDto) -> Unit = {},
    onItemClick: (BaseItemDto) -> Unit = onPlayItem
) {
    var resumeItems by remember { mutableStateOf<List<BaseItemDto>>(emptyList()) }
    var latestItems by remember { mutableStateOf<List<BaseItemDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(serverUrl, accessToken) {
        if (serverUrl.isNotBlank() && accessToken.isNotBlank() && client != null) {
            isLoading = true
            resumeItems = client.getResumeItems(serverUrl, accessToken)
            latestItems = client.getLatestItems(serverUrl, accessToken)
            isLoading = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D12))
    ) {
        item {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_artemis),
                    contentDescription = "Ártemis",
                    modifier = Modifier.height(40.dp)
                )
                Row {
                    IconButton(onClick = onSearch) { Icon(Icons.Default.Search, null, tint = Color.White) }
                    IconButton(onClick = {}) { Icon(Icons.Default.Power, null, tint = Color.Green) }
                    Surface(shape = CircleShape, color = Color(0xFF7C4DFF)) {
                        Text("M", modifier = Modifier.padding(10.dp), color = Color.White, fontSize = 14.sp)
                    }
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF7C4DFF))
                }
            }

            // Continue Watching
            if (resumeItems.isNotEmpty()) {
                Text(
                    "Continuar a Ver",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(resumeItems.size) { index ->
                        MediaCard(item = resumeItems[index], serverUrl = serverUrl, accessToken = accessToken, onClick = { onItemClick(resumeItems[index]) })
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Recently Added
            if (latestItems.isNotEmpty()) {
                Text(
                    "Adicionados Recentemente",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(latestItems.size) { index ->
                        MediaCard(item = latestItems[index], serverUrl = serverUrl, accessToken = accessToken, onClick = { onItemClick(latestItems[index]) })
                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun MediaCard(
    item: BaseItemDto,
    serverUrl: String,
    accessToken: String,
    onClick: () -> Unit = {}
) {
    val imageUrl = item.imageTags?.primary?.let { tag ->
        "$serverUrl/Items/${item.id}/Images/Primary?tag=$tag&maxWidth=400&api_key=$accessToken"
    } ?: item.backdropImageTags?.firstOrNull()?.let { tag ->
        "$serverUrl/Items/${item.id}/Images/Backdrop?tag=$tag&maxWidth=400&api_key=$accessToken"
    }

    Column(modifier = Modifier.width(140.dp).clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1A1A22))
        ) {
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Progress bar for resume items
            item.userData?.playedPercentage?.let { progress ->
                if (progress > 0) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(4.dp),
                        color = Color(0xFF7C4DFF),
                        trackColor = Color.Black.copy(alpha = 0.5f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            item.name ?: "",
            color = Color.White,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            item.productionYear?.toString() ?: "",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}
