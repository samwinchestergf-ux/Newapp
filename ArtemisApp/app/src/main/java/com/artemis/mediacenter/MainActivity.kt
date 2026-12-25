package com.artemis.mediacenter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.artemis.mediacenter.data.api.MediaServerClient
import com.artemis.mediacenter.ui.screens.LoginScreen
import com.artemis.mediacenter.ui.screens.MainNavigation
import com.artemis.mediacenter.ui.theme.ArtemisTheme

class MainActivity : ComponentActivity() {
    private lateinit var client: MediaServerClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = MediaServerClient(this)
        setContent {
            var accentColor by remember { mutableLongStateOf(client.getAccentColor()) }
            ArtemisTheme(accentColor = accentColor) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var session by remember { mutableStateOf(client.getSavedSession()) }
                    if (session == null) {
                        LoginScreen(client = client) { url, token ->
                            session = client.getSavedSession() ?: Triple(url, token, "")
                        }
                    } else {
                        MainNavigation(
                            serverUrl = session!!.first,
                            accessToken = session!!.second,
                            client = client,
                            accentColor = accentColor,
                            onAccentColorChange = {
                                client.setAccentColor(it)
                                accentColor = it
                            },
                            onLogout = {
                                client.clearSession()
                                session = null
                            }
                        )
                    }
                }
            }
        }
    }
}
