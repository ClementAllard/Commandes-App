package com.example.appcommandesmarchenoel.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FAEE8),
    onPrimary = Color(0xFF0B1F45),
    secondary = Color(0xFFEF9A9A),
    onSecondary = Color(0xFF4A0A0A),
    background = Color(0xFF0F1420),
    onBackground = Color(0xFFE3E8F2),
    surface = Color(0xFF161D2E),
    onSurface = Color(0xFFE3E8F2),
    surfaceContainer = Color(0xFF1C2438)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E4C9A),
    onPrimary = Color.White,
    secondary = Color(0xFFC62828),
    onSecondary = Color.White,
    background = Color(0xFFE6EBF3),
    onBackground = Color(0xFF12182A),
    surface = Color(0xFFF4F6FA),
    onSurface = Color(0xFF12182A),
    surfaceContainer = Color.White
)

@Composable
fun AppCommandesMarcheNoelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}