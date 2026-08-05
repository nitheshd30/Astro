package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CelestialDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.Black,
    primaryContainer = CosmicSurfaceVariant,
    onPrimaryContainer = GoldLight,
    secondary = CelestialPurple,
    onSecondary = Color.White,
    tertiary = CelestialCyan,
    background = CosmicBackground,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = GoldDark
)

private val CelestialLightColorScheme = lightColorScheme(
    primary = Color(0xFFB8860B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF8DC),
    onPrimaryContainer = Color(0xFF5B4500),
    secondary = Color(0xFF7E22CE),
    onSecondary = Color.White,
    tertiary = Color(0xFF0284C7),
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun AstroKundaliTheme(
    darkTheme: Boolean = true, // Default to dark cosmic theme for immersive astrology feel
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CelestialDarkColorScheme else CelestialLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
