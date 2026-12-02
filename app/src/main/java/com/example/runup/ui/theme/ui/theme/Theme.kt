package com.example.runup.ui.theme.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RunUpColorScheme = darkColorScheme(
    primary = RunUpGreen,
    onPrimary = Color.White,
    secondary = RunUpPink,
    onSecondary = Color.White,
    tertiary = RunUpTeal,
    onTertiary = Color.White,
    background = RunUpBackground,
    onBackground = Color.White,
    surface = RunUpSurface,
    onSurface = Color.White,
    surfaceVariant = RunUpSurface,
    onSurfaceVariant = RunUpOnSurfaceVariant,
    surfaceContainerHigh = RunUpSurface,
    outline = RunUpOutline,
    error = RunUpError,
    onError = Color.White
)

@Composable
fun RunUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RunUpColorScheme,
        typography = Typography,
        content = content
    )
}
