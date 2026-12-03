package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MinimalLightColorScheme =
  lightColorScheme(
    primary = MinPrimary,
    secondary = MinAccent,
    tertiary = MinGreenHighlight,
    background = MinLightBg,
    surface = MinSurface,
    surfaceVariant = MinSurfaceVariant,
    onPrimary = MinSurface,
    onSecondary = MinSurface,
    onBackground = MinTextPrimary,
    onSurface = MinTextPrimary,
    onSurfaceVariant = MinTextSecondary
  )

@Composable
fun GameGridTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = MinimalLightColorScheme,
    typography = Typography,
    content = content
  )
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  GameGridTheme(content = content)
}
