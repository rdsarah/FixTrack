package com.example.fixtrack_final.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FixTrackColorScheme = lightColorScheme(
    primary = Espresso,
    onPrimary = White,
    primaryContainer = Beige,
    onPrimaryContainer = Walnut,
    secondary = Mocha,
    onSecondary = White,
    secondaryContainer = Taupe,
    onSecondaryContainer = DarkText,
    tertiary = Walnut,
    onTertiary = White,
    background = Ivory,
    onBackground = DarkText,
    surface = White,
    onSurface = DarkText,
    surfaceVariant = Beige,
    onSurfaceVariant = DarkText,
    outline = Taupe
)

@Composable
fun FixTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Consistently apply the warm ivory and beige theme across all system settings
    MaterialTheme(
        colorScheme = FixTrackColorScheme,
        typography = Typography,
        shapes = FixTrackShapes,
        content = content
    )
}
