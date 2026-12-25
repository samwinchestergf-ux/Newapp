package com.artemis.mediacenter.data.api

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URI
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.jellyfin.sdk.Jellyfin
import org.jellyfin.sdk.createJellyfin
import org.jellyfin.sdk.model.ClientInfo
import org.jellyfin.sdk.model.api.BaseItemDto
import org.jellyfin.sdk.model.api.BaseItemKind
import org.jellyfin.sdk.api.client.extensions.itemsApi
import org.jellyfin.sdk.api.client.extensions.userLibraryApi
import org.jellyfin.sdk.api.client.extensions.userViewsApi
import org.jellyfin.sdk.api.client.extensions.playStateApi

class MediaServerClient(private val context: Context) {
    private var jellyfin: Jellyfin? = null
    private val prefs: SharedPreferences = context.getSharedPreferences("artemis_prefs", Context.MODE_PRIVATE)
    private val tokenKeyAlias = "artemis_session_token_v1"
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    init {
        // Keep the Activity/Application context outside the DSL receiver.
        // Inside createJellyfin { }, an unqualified "context" resolves to
        // JellyfinOptions.Builder.context and can otherwise assign null to itself.
        val androidContext = context.applicationContext
        jellyfin = createJellyfin {
            this.context = androidContext
            clientInfo = ClientInfo(name = "Artemis Media Center", version = "1.0.0")
        }
    }

    fun createApi(baseUrl: String, accessToken: String? = null) =
        jellyfin?.createApi(baseUrl = normalizeServerUrl(baseUrl), accessToken = accessToken)
            ?: throw IllegalStateException("Client not initialized")

    /**
     * Normaliza URLs introduzidas pelo utilizador, mantendo caminhos de reverse proxy
     * (por exemplo https://media.exemplo.pt/jellyfin).
     */
    fun normalizeServerUrl(rawUrl: String): String {
        var value = rawUrl.trim()
        require(value.isNotBlank()) { "Indica o endereço do servidor." }
        if (!value.startsWith("http://", ignoreCase = true) &&
            !value.startsWith("https://", ignoreCase = true)
        ) value = "http://$value"

        val uri = URI(value)
        require(uri.scheme.equals("http", true) || uri.scheme.equals("https", true)) {
            "O endereço tem de começar por http:// ou https://."
        }
        require(!uri.host.isNullOrBlank()) { "O endereço do servidor não é válido." }
        require(uri.rawQuery == null && uri.rawFragment == null) {
            "O endereço não deve incluir parâmetros nem fragmentos."
        }
        return value.trimEnd('/')
    }

    private fun apiUrl(baseUrl: String, path: String): String =
        normalizeServerUrl(baseUrl) + "/" + path.trimStart('/')

    private fun getOrCreateDeviceId(): String {
        val existing = prefs.getString("device_id", null)
        if (!existing.isNullOrBlank()) return existing
        val created = UUID.randomUUID().toString()
        prefs.edit().putString("device_id", created).apply()
        return created
    }

    private fun authorizationHeader(): String =
        "MediaBrowser Client=\"Artemis\", Device=\"Android\", DeviceId=\"${getOrCreateDeviceId()}\", Version=\"1.0.1\""

    /** Cifra o token com AES-GCM e uma chave não exportável do Android Keystore. */
    private fun getOrCreateTokenKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(tokenKeyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                tokenKeyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encryptAccessToken(token: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateTokenKey())
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        return "v1:" + Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    private fun decryptAccessToken(stored: String): String {
        require(stored.startsWith("v1:")) { "Formato de token cifrado desconhecido." }
        val combined = Base64.decode(stored.removePrefix("v1:"), Base64.NO_WRAP)
        require(combined.size > 12) { "Dados de sessão incompletos." }
        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateTokenKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(encrypted).toString(Charsets.UTF_8)
    }

    private fun readAccessToken(): String? {
        val encrypted = prefs.getString("access_token_encrypted", null)
        if (!encrypted.isNullOrBlank()) {
            return runCatching { decryptAccessToken(encrypted) }.getOrNull()
        }

        // Migração de sessões antigas: cifra o token legado e remove o valor em texto simples.
        val legacy = prefs.getString("access_token", null) ?: return null
        return runCatching {
            prefs.edit()
                .putString("access_token_encrypted", encryptAccessToken(legacy))
                .remove("access_token")
                .apply()
            legacy
        }.getOrNull()
    }

    /**
     * Guarda os endereços conhecidos. O primeiro é o endereço local/principal;
     * o segundo é opcional e pode ser um endereço externo via Tailscale.
     */
    fun saveServerEndpoints(primaryUrl: String, externalUrl: String? = null) {
        val primary = primaryUrl.trim().takeIf { it.isNotBlank() }?.let(::normalizeServerUrl)
        val external = externalUrl?.trim()?.takeIf { it.isNotBlank() }?.let(::normalizeServerUrl)
        prefs.edit()
            .putString("server_url_primary", primary)
            .putString("server_url_external", external)
            .apply()
    }

    fun getServerEndpoints(): List<String> {
        val primary = prefs.getString("server_url_primary", null)
            ?: prefs.getString("server_url", null)
        val external = prefs.getString("server_url_external", null)
        return listOfNotNull(primary?.takeIf { it.isNotBlank() }, external?.takeIf { it.isNotBlank() })
            .distinct()
    }

    /**
     * Tenta autenticar no endereço principal e, se este falhar, no endereço externo.
     * A sessão fica associada ao endereço que respondeu com sucesso.
     */
    suspend fun authenticateWithEndpoints(
        primaryUrl: String,
        externalUrl: String?,
        username: String,
        password: String
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        val endpoints = try {
            listOfNotNull(
                primaryUrl.trim().takeIf { it.isNotBlank() }?.let(::normalizeServerUrl),
                externalUrl?.trim()?.takeIf { it.isNotBlank() }?.let(::normalizeServerUrl)
            ).distinct().also {
                require(it.isNotEmpty()) { "Indica pelo menos um endereço de servidor." }
            }
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }

        var lastError: Throwable? = null
        for (endpoint in endpoints) {
            val result = authenticate(endpoint, username, password)
            result.fold(
                onSuccess = { token ->
                    saveServerEndpoints(primaryUrl, externalUrl)
                    return@withContext Result.success(endpoint to token)
                },
                onFailure = { lastError = it }
            )
        }
        Result.failure(
            IllegalStateException(
                if (endpoints.size > 1) {
                    "Não foi possível autenticar em nenhum dos endereços local ou externo. Último erro: ${lastError?.message ?: "desconhecido"}"
                } else {
                    lastError?.message ?: "Não foi possível autenticar no servidor."
                },
                lastError
            )
        )
    }

    /** Testa primeiro a disponibilidade HTTP(S), sem exigir credenciais. */
    suspend fun testConnection(baseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val normalized = normalizeServerUrl(baseUrl)
            val request = Request.Builder()
                .url(apiUrl(normalized, "/System/Info/Public"))
                .header("X-Emby-Authorization", authorizationHeader())
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("O servidor respondeu HTTP ${response.code}. Verifica o endereço e a porta.")
                    )
                }
                val body = response.body?.string().orEmpty()
                val serverName = runCatching { JSONObject(body).optString("ServerName") }.getOrNull()
                Result.success(serverName?.takeIf { it.isNotBlank() } ?: "Servidor acessível")
            }
        } catch (e: Exception) {
            val detail = when (e) {
                is java.net.UnknownHostException -> "Não foi possível resolver o endereço. Confirma o IP, domínio ou ligação Tailscale."
                is java.net.ConnectException -> "Não foi possível estabelecer ligação. Confirma se o servidor está ligado e se a porta está correta."
                is java.net.SocketTimeoutException -> "O servidor demorou demasiado tempo a responder."
                is javax.net.ssl.SSLException -> "Falha TLS/SSL. Confirma o certificado e se estás a usar http:// ou https:// corretamente."
                else -> e.message ?: "Erro de ligação desconhecido."
            }
            Result.failure(IllegalStateException(detail, e))
        }
    }

    suspend fun authenticate(baseUrl: String, username: String, password: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val normalized = normalizeServerUrl(baseUrl)
                val payload = JSONObject()
                    .put("Username", username.trim())
                    .put("Pw", password)
                    .toString()
                    .toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url(apiUrl(normalized, "/Users/AuthenticateByName"))
                    .header("X-Emby-Authorization", authorizationHeader())
                    .header("Accept", "application/json")
                    .post(payload)
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val responseText = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        // Jellyfin versions may return either legacy Message or
                        // RFC 7807 ProblemDetails (title/detail). Preserve the
                        // server explanation so HTTP 400 can be diagnosed.
                        val serverMessage = runCatching {
                            val error = JSONObject(responseText)
                            sequenceOf("detail", "Message", "message", "title")
                                .map { key -> error.optString(key).trim() }
                                .firstOrNull { it.isNotBlank() && it != "null" }
                        }.getOrNull()
                        val message = when (response.code) {
                            401, 403 -> serverMessage
                                ?: "Utilizador ou palavra-passe incorretos, ou conta sem permissão."
                            404 -> serverMessage
                                ?: "Endpoint de autenticação não encontrado. Confirma o endereço e o caminho configurado."
                            else -> serverMessage
                                ?: "O servidor respondeu HTTP ${response.code}. Resposta: ${responseText.take(400)}"
                        }
                        return@withContext Result.failure(IllegalStateException("HTTP ${response.code}: $message"))
                    }
                    val json = JSONObject(responseText)
                    val token = json.optString("AccessToken").takeIf { it.isNotBlank() }
                        ?: return@withContext Result.failure(IllegalStateException("O servidor não devolveu um token de acesso."))
                    val displayName = json.optJSONObject("User")?.optString("Name")
                        ?.takeIf { it.isNotBlank() } ?: username.trim()
                    saveSession(normalized, token, displayName)
                    Result.success(token)
                }
            } catch (e: Exception) {
                val message = when (e) {
                    is java.net.UnknownHostException -> "Servidor não encontrado. Confirma o endereço/IP e a ligação Tailscale."
                    is java.net.ConnectException -> "Ligação recusada. Confirma se o serviço está ativo e a porta (normalmente 8096 para HTTP ou 8920 para HTTPS)."
                    is java.net.SocketTimeoutException -> "Tempo de ligação esgotado. O servidor não respondeu."
                    is javax.net.ssl.SSLException -> "Erro de certificado TLS/SSL. Confirma o certificado ou testa o endereço HTTPS correto."
                    else -> e.message ?: "Não foi possível autenticar no servidor."
                }
                Result.failure(IllegalStateException(message, e))
            }
        }

    suspend fun getResumeItems(baseUrl: String, token: String): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.itemsApi.getResumeItems()
            result.content.items ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getLatestItems(baseUrl: String, token: String, limit: Int = 20): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.userLibraryApi.getLatestMedia(limit = limit)
            result.content ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun getItemsByType(baseUrl: String, token: String, type: BaseItemKind, limit: Int = 50): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.itemsApi.getItems(includeItemTypes = listOf(type), limit = limit, recursive = true)
            result.content.items ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSession(baseUrl: String, token: String, username: String) {
        val protectedToken = encryptAccessToken(token)
        prefs.edit()
            .putString("server_url", baseUrl)
            .putString("access_token_encrypted", protectedToken)
            .remove("access_token")
            .putString("username", username)
            .apply()
    }

    fun getSavedSession(): Triple<String, String, String>? {
        val url = prefs.getString("server_url", null) ?: return null
        val token = readAccessToken() ?: return null
        val user = prefs.getString("username", null) ?: return null
        return Triple(url, token, user)
    }

    /**
     * PlaybackInfo is currently not requested by the playback screen.
     * Keep this API boundary until the SDK 1.6 response model is wired to the player.
     * Playback currently uses the server's standard stream endpoint below.
     */
    suspend fun getPlaybackInfo(
        baseUrl: String,
        token: String,
        itemId: String,
        userId: String? = null
    ): PlaybackInfo? = null

    fun buildStreamUrl(baseUrl: String, token: String, itemId: String, mediaSourceId: String? = null): String {
        val source = mediaSourceId ?: itemId
        return "${normalizeServerUrl(baseUrl)}/Videos/$itemId/stream.mp4?static=true&api_key=$token&MediaSourceId=$source"
    }

    fun buildDirectStreamUrl(baseUrl: String, token: String, itemId: String): String {
        return "${normalizeServerUrl(baseUrl)}/Videos/$itemId/stream?static=true&api_key=$token"
    }

    data class PlaybackInfo(
        val streamUrl: String?,
        val mediaSourceId: String?,
        val container: String?,
        val directStreamUrl: String?
    )

    suspend fun getLibraries(baseUrl: String, token: String): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.userViewsApi.getUserViews()
            result.content.items ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }

    suspend fun getLibraryItems(baseUrl: String, token: String, libraryId: java.util.UUID, limit: Int = 100): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.itemsApi.getItems(parentId = libraryId, recursive = true, limit = limit)
            result.content.items ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }

    suspend fun search(baseUrl: String, token: String, query: String): List<BaseItemDto> {
        return try {
            val api = createApi(baseUrl, token)
            val result = api.itemsApi.getItems(searchTerm = query, recursive = true, limit = 50)
            result.content.items ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }

    suspend fun toggleFavorite(baseUrl: String, token: String, itemId: String, isFavorite: Boolean) {
        try {
            val api = createApi(baseUrl, token)
            if (isFavorite) api.userLibraryApi.unmarkFavoriteItem(UUID.fromString(itemId))
            else api.userLibraryApi.markFavoriteItem(UUID.fromString(itemId))
        } catch (_: Exception) {}
    }

    suspend fun markPlayed(baseUrl: String, token: String, itemId: String, played: Boolean) {
        try {
            val api = createApi(baseUrl, token)
            if (played) api.playStateApi.markUnplayedItem(UUID.fromString(itemId))
            else api.playStateApi.markPlayedItem(UUID.fromString(itemId))
        } catch (_: Exception) {}
    }

    fun clearSession() {
        prefs.edit()
            .remove("server_url")
            .remove("server_url_primary")
            .remove("server_url_external")
            .remove("access_token")
            .remove("access_token_encrypted")
            .remove("username")
            .apply()
    }

    fun getAccentColor(): Long = prefs.getLong("accent_color", 0xFF7C4DFF)
    fun setAccentColor(color: Long) { prefs.edit().putLong("accent_color", color).apply() }
}
