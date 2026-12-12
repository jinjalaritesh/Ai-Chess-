package com.example.chess

enum class PieceColor {
  WHITE,
  BLACK;

  fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val value: Int, val symbol: String) {
  PAWN(100, ""),
  KNIGHT(320, "N"),
  BISHOP(330, "B"),
  ROOK(500, "R"),
  QUEEN(900, "Q"),
  KING(20000, "K"),
}

data class ChessPiece(
  val color: PieceColor,
  val type: PieceType,
)

data class Square(val row: Int, val col: Int) {
  val isValid: Boolean
    get() = row in 0..7 && col in 0..7

  val isLight: Boolean
    get() = (row + col) % 2 == 0

  val algebraic: String
    get() = "${'a' + col}${8 - row}"

  companion object {
    fun fromAlgebraic(code: String): Square {
      require(code.length == 2) { "Invalid square: $code" }
      val col = code[0] - 'a'
      val row = 8 - (code[1] - '0')
      return Square(row, col)
    }
  }
}

data class CastlingRights(
  val whiteKingSide: Boolean = true,
  val whiteQueenSide: Boolean = true,
  val blackKingSide: Boolean = true,
  val blackQueenSide: Boolean = true,
) {
  fun toFen(): String {
    val sb = StringBuilder()
    if (whiteKingSide) sb.append('K')
    if (whiteQueenSide) sb.append('Q')
    if (blackKingSide) sb.append('k')
    if (blackQueenSide) sb.append('q')
    return if (sb.isEmpty()) "-" else sb.toString()
  }
}

data class ChessMove(
  val from: Square,
  val to: Square,
  val promotion: PieceType? = null,
  val isCastleKingSide: Boolean = false,
  val isCastleQueenSide: Boolean = false,
  val isEnPassant: Boolean = false,
  val capturedPiece: ChessPiece? = null,
)

data class MoveRecord(
  val move: ChessMove,
  val san: String,
  val movedPiece: ChessPiece,
  val moveNumber: Int,
)

sealed interface GameStatus {
  data class Ongoing(val inCheck: Boolean) : GameStatus

  data class Checkmate(val winner: PieceColor) : GameStatus

  data object Stalemate : GameStatus

  data object DrawInsufficientMaterial : GameStatus

  data object DrawThreefoldRepetition : GameStatus

  data object DrawFiftyMoveRule : GameStatus

  data class Resigned(val winner: PieceColor) : GameStatus

  data object DrawAgreement : GameStatus

  val isTerminal: Boolean
    get() = this !is Ongoing
}

enum class GameMode {
  VS_AI,
  LOCAL_MULTIPLAYER,
}

enum class AiDifficulty(val searchDepth: Int, val randomnessWindow: Int) {
  CASUAL(searchDepth = 2, randomnessWindow = 85),
  CLUB(searchDepth = 3, randomnessWindow = 12),
  MASTER(searchDepth = 4, randomnessWindow = 0),
}

enum class SidePreference {
  WHITE,
  BLACK,
  RANDOM,
}
