package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ObsidianDarkColorScheme = darkColorScheme(
    primary = SleekLavender,
    onPrimary = SleekDarkPurple,
    secondary = Color(0xFF49454F),
    onSecondary = Color(0xFFE6E1E5),
    tertiary = SleekDarkPurple,
    onTertiary = SleekLavender,
    background = DarkBackground,
    onBackground = Color(0xFFE6E1E5),
    surface = DarkSurface,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF49454F),
    error = Color(0xFFF2B8B5)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our handcrafted brand colors exclusively for absolute layout coherence
    content: @Composable () -> Unit,
) {
    // We enforce our premium dark obsidian color scheme so video editing stays high-fidelity, cinema-focused
    MaterialTheme(
        colorScheme = ObsidianDarkColorScheme,
        typography = Typography,
        content = content
    )
}
