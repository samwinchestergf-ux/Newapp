package com.artemis.mediacenter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.artemis.mediacenter.data.api.MediaServerClient
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(client: MediaServerClient, onLoginSuccess: (String, String) -> Unit) {
    var serverUrl by remember { mutableStateOf("") }
    var externalServerUrl by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var connectionMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ártemis", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Media Center", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(48.dp))

        OutlinedTextField(
            value = serverUrl,
            onValueChange = {
                serverUrl = it
                connectionMessage = null
                errorMessage = null
            },
            label = { Text("Endereço local / principal (opcional)") },
            placeholder = { Text("https://jellyfin.example.com") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = externalServerUrl,
            onValueChange = {
                externalServerUrl = it
                connectionMessage = null
                errorMessage = null
            },
            label = { Text("Endereço externo / Tailscale (opcional)") },
            placeholder = { Text("http://100.x.x.x:8096 ou https://...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Utilizador") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Palavra-passe") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            }
        )

        connectionMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
        }
        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                isTesting = true
                errorMessage = null
                connectionMessage = null
                scope.launch {
                    try {
                        val primary = serverUrl.trim()
                        val external = externalServerUrl.trim()
                        val primaryResult = if (primary.isNotBlank()) client.testConnection(primary) else null
                        val externalResult = if (external.isNotBlank()) client.testConnection(external) else null
                        when {
                            primaryResult?.isSuccess == true ->
                                connectionMessage = "Endereço principal acessível: ${primaryResult.getOrNull()}"
                            externalResult?.isSuccess == true ->
                                connectionMessage = if (primaryResult == null) {
                                    "Endereço externo acessível: ${externalResult.getOrNull()}"
                                } else {
                                    "Principal indisponível; endereço externo acessível: ${externalResult.getOrNull()}"
                                }
                            else -> errorMessage = listOfNotNull(
                                primaryResult?.exceptionOrNull()?.message,
                                externalResult?.exceptionOrNull()?.message
                            ).joinToString(" | ").ifBlank { "Indica pelo menos um endereço de servidor." }
                        }
                    } finally {
                        isTesting = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            enabled = !isLoading && !isTesting
        ) {
            if (isTesting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Testar ligação")
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                if ((serverUrl.isBlank() && externalServerUrl.isBlank()) || username.isBlank()) {
                    errorMessage = "Preenche pelo menos um endereço de servidor e o utilizador"
                    return@Button
                }
                isLoading = true
                errorMessage = null
                scope.launch {
                    try {
                        val result = client.authenticateWithEndpoints(
                            primaryUrl = serverUrl,
                            externalUrl = externalServerUrl,
                            username = username.trim(),
                            password = password
                        )
                        result.fold(
                            onSuccess = { (connectedUrl, token) ->
                                connectionMessage = "Ligado a ${connectedUrl}"
                                onLoginSuccess(connectedUrl, token)
                            },
                            onFailure = { errorMessage = it.message ?: "Não foi possível autenticar no servidor" }
                        )
                    } catch (e: Exception) {
                        errorMessage = e.message ?: "Erro de ligação"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = !isLoading && !isTesting
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Entrar")
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Suporta Jellyfin e Emby • endereço local + externo/Tailscale",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
