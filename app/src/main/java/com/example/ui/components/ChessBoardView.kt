package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.Square
import com.example.ui.theme.BoardPalette
import com.example.ui.theme.CheckAlert
import com.example.ui.theme.HintAccent

@Composable
fun ChessBoardView(
  position: ChessPosition,
  palette: BoardPalette,
  isFlipped: Boolean,
  selectedSquare: Square?,
  highlightedTargets: Set<Square>,
  captureTargets: Set<Square>,
  lastMove: ChessMove?,
  hintMove: ChessMove?,
  kingInCheckSquare: Square?,
  showCoordinates: Boolean,
  showLegalMoves: Boolean,
  onSquareTapped: (Square) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.aspectRatio(1f),
    shape = RoundedCornerShape(14.dp),
    color = palette.frameColor,
    tonalElevation = 4.dp,
    shadowElevation = 6.dp,
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(5.dp)
        .clip(RoundedCornerShape(10.dp))
    ) {
      val squareSizeDp = maxWidth / 8f
      val coordFontSize = (squareSizeDp.value * 0.22f).coerceIn(8f, 12f).sp

      Column(modifier = Modifier.fillMaxSize()) {
        for (visualRow in 0..7) {
          val boardRow = if (isFlipped) 7 - visualRow else visualRow
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
          ) {
            for (visualCol in 0..7) {
              val boardCol = if (isFlipped) 7 - visualCol else visualCol
              val square = Square(boardRow, boardCol)
              val piece = position.pieceAt(square)
              val isSelected = selectedSquare == square
              val isLastMove = lastMove?.from == square || lastMove?.to == square
              val isHint = hintMove?.from == square || hintMove?.to == square
              val isTarget = showLegalMoves && square in highlightedTargets
              val isCaptureTarget = showLegalMoves && square in captureTargets
              val isCheckedKing = kingInCheckSquare == square

              val baseColor = if (square.isLight) palette.lightSquare else palette.darkSquare
              val squareBg =
                when {
                  isLastMove -> if (square.isLight) palette.lastMoveLight else palette.lastMoveDark
                  else -> baseColor
                }
              val coordColor = if (square.isLight) palette.coordOnLight else palette.coordOnDark
              val pieceDesc =
                piece?.let { "${it.color.name.lowercase()} ${it.type.name.lowercase()}" } ?: "empty"

              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .background(squareBg)
                  .then(
                    if (isSelected) Modifier.background(palette.selectedHighlight)
                    else Modifier
                  )
                  .then(
                    if (isHint) {
                      Modifier
                        .background(HintAccent.copy(alpha = 0.28f))
                        .border(2.dp, HintAccent)
                    } else Modifier
                  )
                  .testTag("square_${square.algebraic}")
                  .semantics {
                    contentDescription = "Square ${square.algebraic}, $pieceDesc"
                  }
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    role = Role.Button,
                    onClick = { onSquareTapped(square) },
                  ),
                contentAlignment = Alignment.Center,
              ) {
                // King in check radial warning glow
                if (isCheckedKing) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          colors =
                            listOf(
                              CheckAlert.copy(alpha = 0.85f),
                              CheckAlert.copy(alpha = 0.35f),
                              Color.Transparent,
                            )
                        )
                    )
                  }
                }

                // Rank number along left-most visual column
                if (showCoordinates && visualCol == 0) {
                  Text(
                    text = "${8 - boardRow}",
                    color = coordColor,
                    fontSize = coordFontSize,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                      .align(Alignment.TopStart)
                      .padding(start = 2.dp, top = 1.dp),
                  )
                }

                // File letter along bottom-most visual row
                if (showCoordinates && visualRow == 7) {
                  Text(
                    text = "${'a' + boardCol}",
                    color = coordColor,
                    fontSize = coordFontSize,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .padding(end = 2.dp, bottom = 1.dp),
                  )
                }

                // Chess piece graphic
                if (piece != null) {
                  ChessPieceGraphic(
                    piece = piece,
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(squareSizeDp * 0.08f),
                  )
                }

                // Legal move / capture indicators
                if (isCaptureTarget) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = size.minDimension * 0.09f
                    drawCircle(
                      color = Color(0x66000000),
                      radius = (size.minDimension - strokeW) / 2.15f,
                      style = Stroke(width = strokeW),
                    )
                  }
                } else if (isTarget) {
                  Canvas(modifier = Modifier.size(squareSizeDp * 0.32f)) {
                    drawCircle(
                      color = Color(0x4D000000),
                      radius = size.minDimension / 2f,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
