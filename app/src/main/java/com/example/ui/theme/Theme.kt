package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = MidnightCobalt,
    onPrimary = Color(0xFF071742),
    primaryContainer = MidnightCobaltContainer,
    onPrimaryContainer = MidnightOnCobaltContainer,
    secondary = Color(0xFFFFA559),
    onSecondary = Color(0xFF3E1800),
    background = MidnightBackground,
    onBackground = MidnightInk,
    surface = MidnightSurface,
    onSurface = MidnightInk,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MidnightMutedInk,
    outline = MidnightOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DaylightCobalt,
    onPrimary = Color.White,
    primaryContainer = DaylightCobaltContainer,
    onPrimaryContainer = DaylightOnCobaltContainer,
    secondary = Color(0xFFD96B27),
    onSecondary = Color.White,
    background = DaylightBackground,
    onBackground = DaylightInk,
    surface = DaylightSurface,
    onSurface = DaylightInk,
    surfaceVariant = DaylightSurfaceVariant,
    onSurfaceVariant = DaylightMutedInk,
    outline = DaylightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun TaskTrackerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkTaskSemanticColors else LightTaskSemanticColors

  CompositionLocalProvider(LocalTaskColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
