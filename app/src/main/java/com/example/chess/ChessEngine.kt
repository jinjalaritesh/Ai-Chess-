package com.example.chess

data class ChessPosition(
  val pieces: List<ChessPiece?>,
  val sideToMove: PieceColor = PieceColor.WHITE,
  val castlingRights: CastlingRights = CastlingRights(),
  val enPassantTarget: Square? = null,
  val halfMoveClock: Int = 0,
  val fullMoveNumber: Int = 1,
) {
  init {
    require(pieces.size == 64) { "Chess board must have 64 squares" }
  }

  fun pieceAt(row: Int, col: Int): ChessPiece? {
    if (row !in 0..7 || col !in 0..7) return null
    return pieces[row * 8 + col]
  }

  fun pieceAt(square: Square): ChessPiece? = pieceAt(square.row, square.col)

  /** Canonical position key used for threefold repetition detection (ignores move clocks). */
  val repetitionKey: String by lazy {
    val sb = StringBuilder(80)
    for (r in 0..7) {
      var empty = 0
      for (c in 0..7) {
        val p = pieceAt(r, c)
        if (p == null) {
          empty++
        } else {
          if (empty > 0) {
            sb.append(empty)
            empty = 0
          }
          sb.append(pieceToChar(p))
        }
      }
      if (empty > 0) sb.append(empty)
      if (r < 7) sb.append('/')
    }
    sb.append(' ').append(if (sideToMove == PieceColor.WHITE) 'w' else 'b')
    sb.append(' ').append(castlingRights.toFen())
    sb.append(' ').append(enPassantTarget?.algebraic ?: "-")
    sb.toString()
  }

  fun toFen(): String = "$repetitionKey $halfMoveClock $fullMoveNumber"

  companion object {
    const val INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initial(): ChessPosition = fromFen(INITIAL_FEN)

    fun fromFen(fen: String): ChessPosition {
      val parts = fen.trim().split(Regex("\\s+"))
      require(parts.size >= 4) { "Invalid FEN: $fen" }

      val board = MutableList<ChessPiece?>(64) { null }
      val ranks = parts[0].split('/')
      require(ranks.size == 8) { "Invalid FEN ranks: ${parts[0]}" }

      for (r in 0..7) {
        var c = 0
        for (ch in ranks[r]) {
          if (ch.isDigit()) {
            c += ch - '0'
          } else {
            val piece = charToPiece(ch)
            require(c in 0..7) { "FEN row overflow" }
            board[r * 8 + c] = piece
            c++
          }
        }
        require(c == 8) { "FEN row incomplete at rank ${8 - r}" }
      }

      val side = if (parts[1] == "w") PieceColor.WHITE else PieceColor.BLACK
      val castlingStr = parts[2]
      val castling =
        CastlingRights(
          whiteKingSide = 'K' in castlingStr,
          whiteQueenSide = 'Q' in castlingStr,
          blackKingSide = 'k' in castlingStr,
          blackQueenSide = 'q' in castlingStr,
        )
      val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
      val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
      val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

      return ChessPosition(
        pieces = board,
        sideToMove = side,
        castlingRights = castling,
        enPassantTarget = ep,
        halfMoveClock = halfMove,
        fullMoveNumber = fullMove,
      )
    }

    private fun pieceToChar(piece: ChessPiece): Char {
      val c =
        when (piece.type) {
          PieceType.PAWN -> 'p'
          PieceType.KNIGHT -> 'n'
          PieceType.BISHOP -> 'b'
          PieceType.ROOK -> 'r'
          PieceType.QUEEN -> 'q'
          PieceType.KING -> 'k'
        }
      return if (piece.color == PieceColor.WHITE) c.uppercaseChar() else c
    }

    private fun charToPiece(ch: Char): ChessPiece {
      val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
      val type =
        when (ch.lowercaseChar()) {
          'p' -> PieceType.PAWN
          'n' -> PieceType.KNIGHT
          'b' -> PieceType.BISHOP
          'r' -> PieceType.ROOK
          'q' -> PieceType.QUEEN
          'k' -> PieceType.KING
          else -> error("Unknown FEN piece char: $ch")
        }
      return ChessPiece(color, type)
    }
  }
}

object ChessEngine {

  private val KNIGHT_OFFSETS =
    listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
  private val BISHOP_DIRS = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
  private val ROOK_DIRS = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
  private val QUEEN_DIRS = BISHOP_DIRS + ROOK_DIRS
  private val PROMOTION_TYPES =
    listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

  fun findKing(position: ChessPosition, color: PieceColor): Square? {
    for (r in 0..7) {
      for (c in 0..7) {
        val p = position.pieceAt(r, c)
        if (p != null && p.color == color && p.type == PieceType.KING) {
          return Square(r, c)
        }
      }
    }
    return null
  }

  fun isInCheck(position: ChessPosition, color: PieceColor): Boolean {
    val kingSq = findKing(position, color) ?: return false
    return isSquareAttacked(position, kingSq, color.opposite())
  }

  fun isSquareAttacked(position: ChessPosition, target: Square, byColor: PieceColor): Boolean {
    val tr = target.row
    val tc = target.col

    // Pawn attacks
    val pawnSourceRow = if (byColor == PieceColor.WHITE) tr + 1 else tr - 1
    if (pawnSourceRow in 0..7) {
      for (dc in listOf(-1, 1)) {
        val pc = tc + dc
        if (pc in 0..7) {
          val p = position.pieceAt(pawnSourceRow, pc)
          if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
        }
      }
    }

    // Knight attacks
    for ((dr, dc) in KNIGHT_OFFSETS) {
      val nr = tr + dr
      val nc = tc + dc
      if (nr in 0..7 && nc in 0..7) {
        val p = position.pieceAt(nr, nc)
        if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
      }
    }

    // King attacks
    for (dr in -1..1) {
      for (dc in -1..1) {
        if (dr == 0 && dc == 0) continue
        val kr = tr + dr
        val kc = tc + dc
        if (kr in 0..7 && kc in 0..7) {
          val p = position.pieceAt(kr, kc)
          if (p != null && p.color == byColor && p.type == PieceType.KING) return true
        }
      }
    }

    // Bishop / Queen diagonal rays
    for ((dr, dc) in BISHOP_DIRS) {
      var r = tr + dr
      var c = tc + dc
      while (r in 0..7 && c in 0..7) {
        val p = position.pieceAt(r, c)
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
            return true
          }
          break
        }
        r += dr
        c += dc
      }
    }

    // Rook / Queen orthogonal rays
    for ((dr, dc) in ROOK_DIRS) {
      var r = tr + dr
      var c = tc + dc
      while (r in 0..7 && c in 0..7) {
        val p = position.pieceAt(r, c)
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
            return true
          }
          break
        }
        r += dr
        c += dc
      }
    }

    return false
  }

  fun legalMoves(position: ChessPosition): List<ChessMove> {
    val result = ArrayList<ChessMove>(40)
    val side = position.sideToMove
    for (r in 0..7) {
      for (c in 0..7) {
        val p = position.pieceAt(r, c)
        if (p != null && p.color == side) {
          collectLegalMovesForSquare(position, Square(r, c), p, result)
        }
      }
    }
    return result
  }

  fun legalMovesFrom(position: ChessPosition, square: Square): List<ChessMove> {
    val piece = position.pieceAt(square) ?: return emptyList()
    if (piece.color != position.sideToMove) return emptyList()
    val result = ArrayList<ChessMove>(20)
    collectLegalMovesForSquare(position, square, piece, result)
    return result
  }

  private fun collectLegalMovesForSquare(
    position: ChessPosition,
    from: Square,
    piece: ChessPiece,
    out: MutableList<ChessMove>,
  ) {
    val pseudo = ArrayList<ChessMove>(20)
    when (piece.type) {
      PieceType.PAWN -> generatePawnMoves(position, from, piece.color, pseudo)
      PieceType.KNIGHT -> generateJumpMoves(position, from, piece.color, KNIGHT_OFFSETS, pseudo)
      PieceType.BISHOP -> generateSlidingMoves(position, from, piece.color, BISHOP_DIRS, pseudo)
      PieceType.ROOK -> generateSlidingMoves(position, from, piece.color, ROOK_DIRS, pseudo)
      PieceType.QUEEN -> generateSlidingMoves(position, from, piece.color, QUEEN_DIRS, pseudo)
      PieceType.KING -> generateKingMoves(position, from, piece.color, pseudo)
    }

    for (move in pseudo) {
      val next = applyMove(position, move)
      if (!isInCheck(next, piece.color)) {
        out.add(move)
      }
    }
  }

  private fun generatePawnMoves(
    position: ChessPosition,
    from: Square,
    color: PieceColor,
    out: MutableList<ChessMove>,
  ) {
    val dir = if (color == PieceColor.WHITE) -1 else 1
    val startRow = if (color == PieceColor.WHITE) 6 else 1
    val promoRow = if (color == PieceColor.WHITE) 0 else 7

    val oneAhead = Square(from.row + dir, from.col)
    if (oneAhead.isValid && position.pieceAt(oneAhead) == null) {
      if (oneAhead.row == promoRow) {
        for (promo in PROMOTION_TYPES) {
          out.add(ChessMove(from, oneAhead, promotion = promo))
        }
      } else {
        out.add(ChessMove(from, oneAhead))
        if (from.row == startRow) {
          val twoAhead = Square(from.row + dir * 2, from.col)
          if (position.pieceAt(twoAhead) == null) {
            out.add(ChessMove(from, twoAhead))
          }
        }
      }
    }

    for (dc in listOf(-1, 1)) {
      val diag = Square(from.row + dir, from.col + dc)
      if (!diag.isValid) continue
      val targetPiece = position.pieceAt(diag)
      if (targetPiece != null && targetPiece.color != color) {
        if (diag.row == promoRow) {
          for (promo in PROMOTION_TYPES) {
            out.add(ChessMove(from, diag, promotion = promo, capturedPiece = targetPiece))
          }
        } else {
          out.add(ChessMove(from, diag, capturedPiece = targetPiece))
        }
      } else if (position.enPassantTarget == diag) {
        val capturedSq = Square(from.row, diag.col)
        val capturedPawn = position.pieceAt(capturedSq)
        if (capturedPawn != null && capturedPawn.color != color && capturedPawn.type == PieceType.PAWN) {
          out.add(ChessMove(from, diag, isEnPassant = true, capturedPiece = capturedPawn))
        }
      }
    }
  }

  private fun generateJumpMoves(
    position: ChessPosition,
    from: Square,
    color: PieceColor,
    offsets: List<Pair<Int, Int>>,
    out: MutableList<ChessMove>,
  ) {
    for ((dr, dc) in offsets) {
      val nr = from.row + dr
      val nc = from.col + dc
      if (nr !in 0..7 || nc !in 0..7) continue
      val target = position.pieceAt(nr, nc)
      if (target == null || target.color != color) {
        out.add(ChessMove(from, Square(nr, nc), capturedPiece = target))
      }
    }
  }

  private fun generateSlidingMoves(
    position: ChessPosition,
    from: Square,
    color: PieceColor,
    dirs: List<Pair<Int, Int>>,
    out: MutableList<ChessMove>,
  ) {
    for ((dr, dc) in dirs) {
      var r = from.row + dr
      var c = from.col + dc
      while (r in 0..7 && c in 0..7) {
        val target = position.pieceAt(r, c)
        if (target == null) {
          out.add(ChessMove(from, Square(r, c)))
        } else {
          if (target.color != color) {
            out.add(ChessMove(from, Square(r, c), capturedPiece = target))
          }
          break
        }
        r += dr
        c += dc
      }
    }
  }

  private fun generateKingMoves(
    position: ChessPosition,
    from: Square,
    color: PieceColor,
    out: MutableList<ChessMove>,
  ) {
    for (dr in -1..1) {
      for (dc in -1..1) {
        if (dr == 0 && dc == 0) continue
        val nr = from.row + dr
        val nc = from.col + dc
        if (nr !in 0..7 || nc !in 0..7) continue
        val target = position.pieceAt(nr, nc)
        if (target == null || target.color != color) {
          out.add(ChessMove(from, Square(nr, nc), capturedPiece = target))
        }
      }
    }

    // Castling
    val homeRow = if (color == PieceColor.WHITE) 7 else 0
    if (from.row != homeRow || from.col != 4) return
    val opponent = color.opposite()
    if (isSquareAttacked(position, from, opponent)) return

    val canKingSide =
      if (color == PieceColor.WHITE) position.castlingRights.whiteKingSide
      else position.castlingRights.blackKingSide
    if (canKingSide) {
      val rook = position.pieceAt(homeRow, 7)
      if (
        rook != null &&
          rook.color == color &&
          rook.type == PieceType.ROOK &&
          position.pieceAt(homeRow, 5) == null &&
          position.pieceAt(homeRow, 6) == null &&
          !isSquareAttacked(position, Square(homeRow, 5), opponent) &&
          !isSquareAttacked(position, Square(homeRow, 6), opponent)
      ) {
        out.add(ChessMove(from, Square(homeRow, 6), isCastleKingSide = true))
      }
    }

    val canQueenSide =
      if (color == PieceColor.WHITE) position.castlingRights.whiteQueenSide
      else position.castlingRights.blackQueenSide
    if (canQueenSide) {
      val rook = position.pieceAt(homeRow, 0)
      if (
        rook != null &&
          rook.color == color &&
          rook.type == PieceType.ROOK &&
          position.pieceAt(homeRow, 3) == null &&
          position.pieceAt(homeRow, 2) == null &&
          position.pieceAt(homeRow, 1) == null &&
          !isSquareAttacked(position, Square(homeRow, 3), opponent) &&
          !isSquareAttacked(position, Square(homeRow, 2), opponent)
      ) {
        out.add(ChessMove(from, Square(homeRow, 2), isCastleQueenSide = true))
      }
    }
  }

  fun applyMove(position: ChessPosition, move: ChessMove): ChessPosition {
    val nextPieces = position.pieces.toMutableList()
    val movingPiece =
      position.pieceAt(move.from) ?: error("No piece at ${move.from.algebraic}")

    nextPieces[move.from.row * 8 + move.from.col] = null

    if (move.isEnPassant) {
      nextPieces[move.from.row * 8 + move.to.col] = null
    }

    if (move.isCastleKingSide) {
      val rook = nextPieces[move.from.row * 8 + 7]
      nextPieces[move.from.row * 8 + 7] = null
      nextPieces[move.from.row * 8 + 5] = rook
    } else if (move.isCastleQueenSide) {
      val rook = nextPieces[move.from.row * 8 + 0]
      nextPieces[move.from.row * 8 + 0] = null
      nextPieces[move.from.row * 8 + 3] = rook
    }

    val placedPiece =
      if (move.promotion != null) ChessPiece(movingPiece.color, move.promotion)
      else movingPiece
    nextPieces[move.to.row * 8 + move.to.col] = placedPiece

    // Update castling rights
    var wk = position.castlingRights.whiteKingSide
    var wq = position.castlingRights.whiteQueenSide
    var bk = position.castlingRights.blackKingSide
    var bq = position.castlingRights.blackQueenSide

    if (movingPiece.type == PieceType.KING) {
      if (movingPiece.color == PieceColor.WHITE) {
        wk = false
        wq = false
      } else {
        bk = false
        bq = false
      }
    }
    if (move.from == Square(7, 7) || move.to == Square(7, 7)) wk = false
    if (move.from == Square(7, 0) || move.to == Square(7, 0)) wq = false
    if (move.from == Square(0, 7) || move.to == Square(0, 7)) bk = false
    if (move.from == Square(0, 0) || move.to == Square(0, 0)) bq = false

    // Update en passant target
    val nextEp =
      if (movingPiece.type == PieceType.PAWN && kotlin.math.abs(move.to.row - move.from.row) == 2) {
        Square((move.from.row + move.to.row) / 2, move.from.col)
      } else {
        null
      }

    val isCapture = move.capturedPiece != null || move.isEnPassant
    val nextHalfMove =
      if (movingPiece.type == PieceType.PAWN || isCapture) 0 else position.halfMoveClock + 1
    val nextFullMove =
      if (position.sideToMove == PieceColor.BLACK) position.fullMoveNumber + 1
      else position.fullMoveNumber

    return ChessPosition(
      pieces = nextPieces,
      sideToMove = position.sideToMove.opposite(),
      castlingRights = CastlingRights(wk, wq, bk, bq),
      enPassantTarget = nextEp,
      halfMoveClock = nextHalfMove,
      fullMoveNumber = nextFullMove,
    )
  }

  fun computeSan(
    before: ChessPosition,
    move: ChessMove,
    after: ChessPosition,
    nextLegalMoves: List<ChessMove>,
  ): String {
    val piece = before.pieceAt(move.from) ?: return move.to.algebraic
    val inCheck = isInCheck(after, after.sideToMove)
    val suffix =
      when {
        inCheck && nextLegalMoves.isEmpty() -> "#"
        inCheck -> "+"
        else -> ""
      }

    if (move.isCastleKingSide) return "O-O$suffix"
    if (move.isCastleQueenSide) return "O-O-O$suffix"

    val sb = StringBuilder()
    val isCapture = move.capturedPiece != null || move.isEnPassant

    if (piece.type == PieceType.PAWN) {
      if (isCapture) {
        sb.append('a' + move.from.col).append('x')
      }
      sb.append(move.to.algebraic)
      if (move.promotion != null) {
        sb.append('=').append(move.promotion.symbol)
      }
    } else {
      sb.append(piece.type.symbol)
      // Disambiguation if another identical piece can legally reach the same destination
      val siblings =
        legalMoves(before).filter {
          it.from != move.from &&
            it.to == move.to &&
            before.pieceAt(it.from)?.type == piece.type
        }
      if (siblings.isNotEmpty()) {
        val sameFile = siblings.any { it.from.col == move.from.col }
        val sameRank = siblings.any { it.from.row == move.from.row }
        if (!sameFile) {
          sb.append('a' + move.from.col)
        } else if (!sameRank) {
          sb.append(8 - move.from.row)
        } else {
          sb.append(move.from.algebraic)
        }
      }
      if (isCapture) sb.append('x')
      sb.append(move.to.algebraic)
    }

    sb.append(suffix)
    return sb.toString()
  }

  fun evaluateStatus(
    position: ChessPosition,
    positionCounts: Map<String, Int>,
    legalMovesOverride: List<ChessMove>? = null,
  ): GameStatus {
    val moves = legalMovesOverride ?: legalMoves(position)
    val inCheck = isInCheck(position, position.sideToMove)

    if (moves.isEmpty()) {
      return if (inCheck) {
        GameStatus.Checkmate(position.sideToMove.opposite())
      } else {
        GameStatus.Stalemate
      }
    }
    if ((positionCounts[position.repetitionKey] ?: 0) >= 3) {
      return GameStatus.DrawThreefoldRepetition
    }
    if (position.halfMoveClock >= 100) {
      return GameStatus.DrawFiftyMoveRule
    }
    if (hasInsufficientMaterial(position)) {
      return GameStatus.DrawInsufficientMaterial
    }
    return GameStatus.Ongoing(inCheck = inCheck)
  }

  fun hasInsufficientMaterial(position: ChessPosition): Boolean {
    val whitePieces = mutableListOf<Pair<PieceType, Square>>()
    val blackPieces = mutableListOf<Pair<PieceType, Square>>()

    for (r in 0..7) {
      for (c in 0..7) {
        val p = position.pieceAt(r, c) ?: continue
        if (p.type == PieceType.PAWN || p.type == PieceType.ROOK || p.type == PieceType.QUEEN) {
          return false
        }
        if (p.type != PieceType.KING) {
          val entry = p.type to Square(r, c)
          if (p.color == PieceColor.WHITE) whitePieces.add(entry) else blackPieces.add(entry)
        }
      }
    }

    val totalMinors = whitePieces.size + blackPieces.size
    if (totalMinors <= 1) return true
    if (whitePieces.size == 1 && blackPieces.size == 1) {
      val (wt, ws) = whitePieces[0]
      val (bt, bs) = blackPieces[0]
      if (wt == PieceType.BISHOP && bt == PieceType.BISHOP && ws.isLight == bs.isLight) {
        return true
      }
    }
    return false
  }
}
