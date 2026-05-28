package com.novaday.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NovaDarkColorScheme = darkColorScheme(
    primary          = NovaPurple,
    onPrimary        = Color.White,
    background       = Color(0xFF050514),
    onBackground     = Color.White,
    surface          = NovaSurface,
    onSurface        = Color.White,
    surfaceVariant   = NovaSurfaceAlt,
    onSurfaceVariant = NovaWhiteAlpha60
)

@Composable
fun NovaDayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NovaDarkColorScheme,
        typography  = NovaDayTypography,
        content     = content
    )
}