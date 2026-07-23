package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = EditorialBrand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDE8F0),
    onPrimaryContainer = EditorialBrand,
    secondary = EditorialGold,
    onSecondary = Color.White,
    tertiary = EditorialAudio,
    onTertiary = Color.White,
    background = EditorialBackground,
    onBackground = EditorialInk,
    surface = EditorialSurface,
    onSurface = EditorialInk,
    surfaceVariant = EditorialSurfaceVariant,
    onSurfaceVariant = EditorialInkSoft,
    outline = EditorialBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = EditorialBrand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4D182E),
    onPrimaryContainer = Color(0xFFFFD9E4),
    secondary = EditorialGold,
    onSecondary = Color.Black,
    tertiary = EditorialAudio,
    onTertiary = Color.White,
    background = Color(0xFF141211),
    onBackground = Color(0xFFEFECE8),
    surface = Color(0xFF1E1B1A),
    onSurface = Color(0xFFEFECE8),
    surfaceVariant = Color(0xFF2A2725),
    onSurfaceVariant = Color(0xFFB3ADA6),
    outline = Color(0xFF403B37)
)

@Composable
fun ConfideTheme(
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

