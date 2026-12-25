package com.aha7dev.a7voice.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    secondary = Color(0xFF3B82F6),
    background = Color(0xFF05080D),
    surface = Color(0xFF0D141F),
    error = Color(0xFFEF4444)
)

@Composable
fun VoiceLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}
