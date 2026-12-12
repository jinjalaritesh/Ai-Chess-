package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand & Surface Palette — Heritage Chess Club
val EmeraldPrimary = Color(0xFF1F6344)
val EmeraldPrimaryContainer = Color(0xFFD2F0DE)
val EmeraldOnPrimaryContainer = Color(0xFF06291A)
val EmeraldBright = Color(0xFF6AD5A0)
val EmeraldDarkContainer = Color(0xFF12462E)

val BrassAccent = Color(0xFFC59333)
val BrassContainer = Color(0xFFF9EBD0)
val BrassOnContainer = Color(0xFF342200)
val BrassDark = Color(0xFFE5BA66)
val BrassDarkContainer = Color(0xFF4D3810)

val ParchmentBackground = Color(0xFFF6F3EC)
val ParchmentSurface = Color(0xFFFFFDF8)
val ParchmentSurfaceVariant = Color(0xFFEAE4D7)
val InkOnLight = Color(0xFF1A1E1C)
val InkMutedLight = Color(0xFF5A625E)
val OutlineLight = Color(0xFFD0C9BA)

val ClubDarkBackground = Color(0xFF121614)
val ClubDarkSurface = Color(0xFF1B211E)
val ClubDarkSurfaceVariant = Color(0xFF262E2A)
val IvoryOnDark = Color(0xFFF2EFE8)
val IvoryMutedDark = Color(0xFFA7B0AA)
val OutlineDark = Color(0xFF39443E)

val CheckAlert = Color(0xFFD9383A)
val CheckAlertDark = Color(0xFFFF6B6B)
val HintAccent = Color(0xFF3A8DDE)

enum class BoardPalette(
  val lightSquare: Color,
  val darkSquare: Color,
  val selectedHighlight: Color,
  val lastMoveLight: Color,
  val lastMoveDark: Color,
  val frameColor: Color,
  val coordOnLight: Color,
  val coordOnDark: Color,
) {
  TOURNAMENT(
    lightSquare = Color(0xFFEEEED2),
    darkSquare = Color(0xFF547D5C),
    selectedHighlight = Color(0x88F6F669),
    lastMoveLight = Color(0xFFF6F682),
    lastMoveDark = Color(0xFFBACA44),
    frameColor = Color(0xFF243829),
    coordOnLight = Color(0xFF547D5C),
    coordOnDark = Color(0xFFEEEED2),
  ),
  WALNUT(
    lightSquare = Color(0xFFF0DEC2),
    darkSquare = Color(0xFFA6754B),
    selectedHighlight = Color(0x88FFD966),
    lastMoveLight = Color(0xFFF7E48A),
    lastMoveDark = Color(0xFFC9A64C),
    frameColor = Color(0xFF472F1E),
    coordOnLight = Color(0xFFA6754B),
    coordOnDark = Color(0xFFF0DEC2),
  ),
  SLATE(
    lightSquare = Color(0xFFE4E8EE),
    darkSquare = Color(0xFF5C6878),
    selectedHighlight = Color(0x887EC8FF),
    lastMoveLight = Color(0xFFB8D9F5),
    lastMoveDark = Color(0xFF5A8FB8),
    frameColor = Color(0xFF262D36),
    coordOnLight = Color(0xFF5C6878),
    coordOnDark = Color(0xFFE4E8EE),
  ),
}
