package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldBright,
    onPrimary = Color(0xFF042114),
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = EmeraldPrimaryContainer,
    secondary = BrassDark,
    onSecondary = Color(0xFF281B00),
    secondaryContainer = BrassDarkContainer,
    onSecondaryContainer = BrassContainer,
    background = ClubDarkBackground,
    onBackground = IvoryOnDark,
    surface = ClubDarkSurface,
    onSurface = IvoryOnDark,
    surfaceVariant = ClubDarkSurfaceVariant,
    onSurfaceVariant = IvoryMutedDark,
    outline = OutlineDark,
    error = CheckAlertDark,
    onError = Color(0xFF3E0003),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = BrassAccent,
    onSecondary = Color.White,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = BrassOnContainer,
    background = ParchmentBackground,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight,
    error = CheckAlert,
    onError = Color.White,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
  )

@Composable
fun CrownChessTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
