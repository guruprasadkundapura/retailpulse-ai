package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PulseBlue,
    secondary = PulseTeal,
    tertiary = PulseOrange,
    error = PulseRed,
    background = SlateBg,
    surface = SlateSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = HighActive,
    onSurface = HighActive,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = HighMuted,
    outline = HighBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    // Force dark theme as requested for "modern dark enterprise SaaS design"
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
