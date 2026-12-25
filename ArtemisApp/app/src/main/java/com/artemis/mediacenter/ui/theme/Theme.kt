package com.artemis.mediacenter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun ArtemisTheme(accentColor: Long = 0xFF7C4DFF, content: @Composable () -> Unit) {
    val accent = Color(accentColor)
    val scheme = darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        secondary = accent.copy(alpha = 0.82f),
        background = Color(0xFF0D0D12),
        surface = Color(0xFF1A1A22),
        surfaceVariant = Color(0xFF252530),
        onBackground = Color(0xFFE0E0E0),
        onSurface = Color(0xFFE0E0E0)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
