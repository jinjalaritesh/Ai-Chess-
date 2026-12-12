package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType

private val WhitePieceFill = Color(0xFFFCF9F2)
private val WhitePieceShade = Color(0xFFE6DEC8)
private val WhitePieceStroke = Color(0xFF23262A)

private val BlackPieceFill = Color(0xFF23262B)
private val BlackPieceShade = Color(0xFF141619)
private val BlackPieceStroke = Color(0xFF0E1012)
private val BlackDetailStroke = Color(0xFFDCD6C8)

@Composable
fun ChessPieceGraphic(
  piece: ChessPiece,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val s = size.minDimension / 100f
    val isWhite = piece.color == PieceColor.WHITE
    val fill = if (isWhite) WhitePieceFill else BlackPieceFill
    val shade = if (isWhite) WhitePieceShade else BlackPieceShade
    val outline = if (isWhite) WhitePieceStroke else BlackPieceStroke
    val detail = if (isWhite) WhitePieceStroke else BlackDetailStroke

    scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
      when (piece.type) {
        PieceType.PAWN -> drawPawn(fill, shade, outline, detail)
        PieceType.ROOK -> drawRook(fill, shade, outline, detail)
        PieceType.KNIGHT -> drawKnight(fill, shade, outline, detail)
        PieceType.BISHOP -> drawBishop(fill, shade, outline, detail)
        PieceType.QUEEN -> drawQueen(fill, shade, outline, detail)
        PieceType.KING -> drawKing(fill, shade, outline, detail)
      }
    }
  }
}

private fun DrawScope.drawFilledOutlined(
  path: Path,
  fill: Color,
  outline: Color,
  strokeWidth: Float = 3.2f,
) {
  drawPath(path = path, color = fill)
  drawPath(
    path = path,
    color = outline,
    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawPawn(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  val body = Path().apply {
    moveTo(28f, 84f)
    lineTo(72f, 84f)
    lineTo(72f, 77f)
    lineTo(64f, 71f)
    cubicTo(61f, 60f, 57f, 49f, 56f, 43f)
    lineTo(62f, 41f)
    lineTo(62f, 36f)
    lineTo(38f, 36f)
    lineTo(38f, 41f)
    lineTo(44f, 43f)
    cubicTo(43f, 49f, 39f, 60f, 36f, 71f)
    lineTo(28f, 77f)
    close()
  }
  drawFilledOutlined(body, fill, outline)

  // Base rim highlight/shade
  drawLine(
    color = detail,
    start = Offset(31f, 77f),
    end = Offset(69f, 77f),
    strokeWidth = 2.4f,
    cap = StrokeCap.Round,
  )

  // Head
  drawCircle(color = fill, radius = 12.5f, center = Offset(50f, 24f))
  drawCircle(
    color = shade,
    radius = 12.5f,
    center = Offset(50f, 24f),
    style = Stroke(width = 2.5f),
  )
  drawCircle(
    color = outline,
    radius = 12.5f,
    center = Offset(50f, 24f),
    style = Stroke(width = 3.2f),
  )
}

private fun DrawScope.drawRook(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  val path = Path().apply {
    moveTo(24f, 84f)
    lineTo(76f, 84f)
    lineTo(76f, 76f)
    lineTo(68f, 70f)
    lineTo(66f, 38f)
    lineTo(72f, 33f)
    lineTo(72f, 18f)
    lineTo(62f, 18f)
    lineTo(62f, 25f)
    lineTo(55f, 25f)
    lineTo(55f, 18f)
    lineTo(45f, 18f)
    lineTo(45f, 25f)
    lineTo(38f, 25f)
    lineTo(38f, 18f)
    lineTo(28f, 18f)
    lineTo(28f, 33f)
    lineTo(34f, 38f)
    lineTo(32f, 70f)
    lineTo(24f, 76f)
    close()
  }
  drawFilledOutlined(path, fill, outline)

  // Architectural lines
  drawLine(color = detail, start = Offset(35f, 38f), end = Offset(65f, 38f), strokeWidth = 2.6f)
  drawLine(color = detail, start = Offset(33f, 70f), end = Offset(67f, 70f), strokeWidth = 2.6f)
  drawLine(color = detail, start = Offset(27f, 77f), end = Offset(73f, 77f), strokeWidth = 2.2f)
  drawLine(color = shade, start = Offset(50f, 43f), end = Offset(50f, 65f), strokeWidth = 2.5f)
}

private fun DrawScope.drawKnight(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  val base = Path().apply {
    moveTo(24f, 84f)
    lineTo(76f, 84f)
    lineTo(76f, 76f)
    lineTo(68f, 70f)
    lineTo(32f, 70f)
    lineTo(24f, 76f)
    close()
  }
  val body = Path().apply {
    moveTo(33f, 70f)
    cubicTo(35f, 56f, 43f, 47f, 46f, 42f)
    cubicTo(40f, 45f, 32f, 50f, 25f, 47f)
    cubicTo(20f, 44f, 22f, 37f, 27f, 33f)
    lineTo(36f, 24f)
    lineTo(35f, 15f)
    lineTo(44f, 20f)
    lineTo(49f, 13f)
    lineTo(54f, 21f)
    cubicTo(68f, 25f, 76f, 42f, 70f, 70f)
    close()
  }
  drawFilledOutlined(body, fill, outline)
  drawFilledOutlined(base, fill, outline)

  // Eye & mane accents
  drawCircle(color = detail, radius = 2.6f, center = Offset(39f, 30f))
  drawLine(color = detail, start = Offset(28f, 42f), end = Offset(31f, 40f), strokeWidth = 2.2f)
  val mane = Path().apply {
    moveTo(56f, 27f)
    cubicTo(64f, 35f, 67f, 48f, 64f, 64f)
  }
  drawPath(
    path = mane,
    color = detail,
    style = Stroke(width = 2.4f, cap = StrokeCap.Round),
  )
  drawLine(color = detail, start = Offset(27f, 77f), end = Offset(73f, 77f), strokeWidth = 2.2f)
  // Subtle chest curve
  val chest = Path().apply {
    moveTo(46f, 46f)
    cubicTo(42f, 54f, 40f, 61f, 40f, 67f)
  }
  drawPath(path = chest, color = shade, style = Stroke(width = 2.2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawBishop(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  val body = Path().apply {
    moveTo(25f, 84f)
    lineTo(75f, 84f)
    lineTo(75f, 77f)
    lineTo(66f, 71f)
    lineTo(60f, 56f)
    cubicTo(68f, 48f, 68f, 31f, 50f, 20f)
    cubicTo(32f, 31f, 32f, 48f, 40f, 56f)
    lineTo(34f, 71f)
    lineTo(25f, 77f)
    close()
  }
  drawFilledOutlined(body, fill, outline)

  // Top finial
  drawCircle(color = fill, radius = 5f, center = Offset(50f, 15f))
  drawCircle(color = outline, radius = 5f, center = Offset(50f, 15f), style = Stroke(width = 2.8f))

  // Mitre cleft & collar
  drawLine(
    color = detail,
    start = Offset(44f, 34f),
    end = Offset(55f, 45f),
    strokeWidth = 2.8f,
    cap = StrokeCap.Round,
  )
  drawLine(color = detail, start = Offset(39f, 57f), end = Offset(61f, 57f), strokeWidth = 2.5f)
  drawLine(color = detail, start = Offset(34f, 71f), end = Offset(66f, 71f), strokeWidth = 2.4f)
  drawLine(color = shade, start = Offset(28f, 78f), end = Offset(72f, 78f), strokeWidth = 2.2f)
}

private fun DrawScope.drawQueen(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  val body = Path().apply {
    moveTo(24f, 84f)
    lineTo(76f, 84f)
    lineTo(76f, 76f)
    lineTo(68f, 70f)
    lineTo(79f, 31f)
    lineTo(62f, 46f)
    lineTo(63f, 23f)
    lineTo(50f, 43f)
    lineTo(37f, 23f)
    lineTo(38f, 46f)
    lineTo(21f, 31f)
    lineTo(32f, 70f)
    lineTo(24f, 76f)
    close()
  }
  drawFilledOutlined(body, fill, outline)

  // Crown pearls
  val pearls = listOf(
    Offset(20f, 28f),
    Offset(36f, 20f),
    Offset(50f, 17f),
    Offset(64f, 20f),
    Offset(80f, 28f),
  )
  // Center spire line
  drawLine(
    color = outline,
    start = Offset(50f, 43f),
    end = Offset(50f, 21f),
    strokeWidth = 3f,
  )
  pearls.forEach { pt ->
    drawCircle(color = fill, radius = 4.2f, center = pt)
    drawCircle(color = outline, radius = 4.2f, center = pt, style = Stroke(width = 2.5f))
  }

  // Bands
  drawLine(color = detail, start = Offset(33f, 67f), end = Offset(67f, 67f), strokeWidth = 2.4f)
  drawLine(color = detail, start = Offset(28f, 77f), end = Offset(72f, 77f), strokeWidth = 2.2f)
  drawCircle(color = shade, radius = 2.6f, center = Offset(50f, 56f))
}

private fun DrawScope.drawKing(
  fill: Color,
  shade: Color,
  outline: Color,
  detail: Color,
) {
  // Cross on top
  drawLine(
    color = outline,
    start = Offset(50f, 9f),
    end = Offset(50f, 27f),
    strokeWidth = 4.5f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = outline,
    start = Offset(42f, 16f),
    end = Offset(58f, 16f),
    strokeWidth = 4.2f,
    cap = StrokeCap.Round,
  )

  val crownBody = Path().apply {
    moveTo(25f, 84f)
    lineTo(75f, 84f)
    lineTo(75f, 76f)
    lineTo(68f, 70f)
    cubicTo(78f, 56f, 80f, 38f, 68f, 32f)
    cubicTo(60f, 28f, 54f, 34f, 50f, 38f)
    cubicTo(46f, 34f, 40f, 28f, 32f, 32f)
    cubicTo(20f, 38f, 22f, 56f, 32f, 70f)
    lineTo(25f, 76f)
    close()
  }
  drawFilledOutlined(crownBody, fill, outline)

  // Center jewel / rib
  drawLine(
    color = detail,
    start = Offset(50f, 38f),
    end = Offset(50f, 66f),
    strokeWidth = 2.6f,
    cap = StrokeCap.Round,
  )
  drawLine(color = detail, start = Offset(33f, 67f), end = Offset(67f, 67f), strokeWidth = 2.5f)
  drawLine(color = detail, start = Offset(28f, 77f), end = Offset(72f, 77f), strokeWidth = 2.2f)
  drawCircle(color = shade, radius = 3.2f, center = Offset(50f, 29f))
}

@Preview(showBackground = true)
@Composable
private fun ChessPiecesPreview() {
  ChessPieceGraphic(
    piece = ChessPiece(PieceColor.WHITE, PieceType.KNIGHT),
    modifier = Modifier.size(64.dp),
  )
}
