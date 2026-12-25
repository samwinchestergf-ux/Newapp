package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.artemis.mediacenter.data.api.MediaServerClient
import kotlinx.coroutines.delay
import org.jellyfin.sdk.model.api.BaseItemDto

@Composable
fun SearchScreen(
    serverUrl: String,
    accessToken: String,
    client: MediaServerClient?,
    onBack: () -> Unit,
    onItemClick: (BaseItemDto) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<BaseItemDto>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }

    LaunchedEffect(query, serverUrl, accessToken, client) {
        val term = query.trim()
        if (term.length < 2 || client == null) {
            results = emptyList()
            isSearching = false
            searched = false
        } else {
            delay(350)
            isSearching = true
            searched = true
            results = client.search(serverUrl, accessToken, term)
            isSearching = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Pesquisar no servidor") },
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
        }
        when {
            isSearching -> Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            query.trim().length < 2 -> Text("Escreve pelo menos 2 caracteres.", color = Color.Gray, modifier = Modifier.padding(12.dp))
            results.isEmpty() && searched -> Text("Não foram encontrados resultados.", color = Color.Gray, modifier = Modifier.padding(12.dp))
        }
        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(results) { item ->
                TextButton(onClick = { onItemClick(item) }, modifier = Modifier.fillMaxWidth()) {
                    Text(item.name ?: "Sem título", color = Color.White, modifier = Modifier.weight(1f))
                    Text(item.productionYear?.toString() ?: "", color = Color.Gray)
                }
            }
        }
    }
}
