package com.example.chess

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

  @Test
  fun `initial position has 20 legal moves`() {
    val pos = ChessPosition.initial()
    val moves = ChessEngine.legalMoves(pos)
    assertEquals(20, moves.size)
  }

  @Test
  fun `fools mate results in checkmate for black`() {
    var pos = ChessPosition.initial()
    val sequence = listOf("f2" to "f3", "e7" to "e5", "g2" to "g4", "d8" to "h4")
    for ((from, to) in sequence) {
      val move =
        ChessEngine.legalMoves(pos).first {
          it.from == Square.fromAlgebraic(from) && it.to == Square.fromAlgebraic(to)
        }
      pos = ChessEngine.applyMove(pos, move)
    }
    val status = ChessEngine.evaluateStatus(pos, emptyMap())
    assertEquals(GameStatus.Checkmate(PieceColor.BLACK), status)
  }

  @Test
  fun `en passant capture is legal only immediately after double pawn push`() {
    // White pawn on e5, Black pawn on d7 plays d7-d5
    val fen = "rnbqkbnr/pppppppp/8/4P3/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 2"
    var pos = ChessPosition.fromFen(fen)
    val d7d5 =
      ChessEngine.legalMoves(pos).first {
        it.from == Square.fromAlgebraic("d7") && it.to == Square.fromAlgebraic("d5")
      }
    pos = ChessEngine.applyMove(pos, d7d5)

    val epMove =
      ChessEngine.legalMovesFrom(pos, Square.fromAlgebraic("e5")).firstOrNull {
        it.to == Square.fromAlgebraic("d6") && it.isEnPassant
      }
    assertNotNull(epMove)

    val afterEp = ChessEngine.applyMove(pos, epMove!!)
    assertNull(afterEp.pieceAt(Square.fromAlgebraic("d5")))
    assertEquals(ChessPiece(PieceColor.WHITE, PieceType.PAWN), afterEp.pieceAt(Square.fromAlgebraic("d6")))
  }

  @Test
  fun `castling moves both king and rook and is blocked when square attacked`() {
    val fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"
    val pos = ChessPosition.fromFen(fen)
    val kingMoves = ChessEngine.legalMovesFrom(pos, Square.fromAlgebraic("e1"))
    assertTrue(kingMoves.any { it.isCastleKingSide && it.to == Square.fromAlgebraic("g1") })
    assertTrue(kingMoves.any { it.isCastleQueenSide && it.to == Square.fromAlgebraic("c1") })

    val castleKing = kingMoves.first { it.isCastleKingSide }
    val afterCastle = ChessEngine.applyMove(pos, castleKing)
    assertEquals(ChessPiece(PieceColor.WHITE, PieceType.KING), afterCastle.pieceAt(Square.fromAlgebraic("g1")))
    assertEquals(ChessPiece(PieceColor.WHITE, PieceType.ROOK), afterCastle.pieceAt(Square.fromAlgebraic("f1")))
    assertNull(afterCastle.pieceAt(Square.fromAlgebraic("h1")))

    // Black rook on f8 attacks f1, preventing kingside castling
    val attackedFen = "5r2/8/8/8/8/8/8/R3K2R w KQ - 0 1"
    val attackedPos = ChessPosition.fromFen(attackedFen)
    val attackedKingMoves = ChessEngine.legalMovesFrom(attackedPos, Square.fromAlgebraic("e1"))
    assertFalse(attackedKingMoves.any { it.isCastleKingSide })
    assertTrue(attackedKingMoves.any { it.isCastleQueenSide })
  }

  @Test
  fun `pawn promotion generates four promotion options and updates board`() {
    val fen = "4k3/P7/8/8/8/8/8/4K3 w - - 0 1"
    val pos = ChessPosition.fromFen(fen)
    val promoMoves = ChessEngine.legalMovesFrom(pos, Square.fromAlgebraic("a7"))
    assertEquals(4, promoMoves.size)
    val queenPromo = promoMoves.first { it.promotion == PieceType.QUEEN }
    val after = ChessEngine.applyMove(pos, queenPromo)
    assertEquals(ChessPiece(PieceColor.WHITE, PieceType.QUEEN), after.pieceAt(Square.fromAlgebraic("a8")))
  }

  @Test
  fun `stalemate, fifty move rule, threefold repetition, and insufficient material detected`() {
    val stalematePos = ChessPosition.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
    assertEquals(GameStatus.Stalemate, ChessEngine.evaluateStatus(stalematePos, emptyMap()))

    val insufficientPos = ChessPosition.fromFen("8/8/4k3/8/8/3B4/4K3/8 w - - 0 1")
    assertEquals(
      GameStatus.DrawInsufficientMaterial,
      ChessEngine.evaluateStatus(insufficientPos, emptyMap()),
    )

    val fiftyMovePos = ChessPosition.fromFen("4k3/8/8/8/8/8/4R3/4K3 w - - 100 60")
    assertEquals(GameStatus.DrawFiftyMoveRule, ChessEngine.evaluateStatus(fiftyMovePos, emptyMap()))

    val repPos = ChessPosition.initial()
    assertEquals(
      GameStatus.DrawThreefoldRepetition,
      ChessEngine.evaluateStatus(repPos, mapOf(repPos.repetitionKey to 3)),
    )
  }

  @Test
  fun `san disambiguation formats file and rank collisions`() {
    // Two knights on b1 and f3 can both move to d2
    val fen = "4k3/8/8/8/8/5N2/8/1N2K3 w - - 0 1"
    val pos = ChessPosition.fromFen(fen)
    val move =
      ChessEngine.legalMovesFrom(pos, Square.fromAlgebraic("b1")).first {
        it.to == Square.fromAlgebraic("d2")
      }
    val after = ChessEngine.applyMove(pos, move)
    val san = ChessEngine.computeSan(pos, move, after, ChessEngine.legalMoves(after))
    assertEquals("Nbd2", san)
  }

  @Test
  fun `ai finds mate in one`() = runTest {
    // Black king on g8 boxed in by f7/g7/h7 pawns; White Re1 delivers Re8# mate in 1
    val fen = "6k1/5ppp/8/8/8/8/8/4R1K1 w - - 0 1"
    val pos = ChessPosition.fromFen(fen)
    val best = ChessAi.findBestMove(pos, AiDifficulty.MASTER)
    assertNotNull(best)
    val after = ChessEngine.applyMove(pos, best!!)
    assertEquals(
      GameStatus.Checkmate(PieceColor.WHITE),
      ChessEngine.evaluateStatus(after, emptyMap()),
    )
  }

  @Test
  fun `ai captures undefended queen instead of passive move`() = runTest {
    val fen = "4k3/8/8/3q4/5N2/8/8/4K3 w - - 0 1"
    val pos = ChessPosition.fromFen(fen)
    val best = ChessAi.findBestMove(pos, AiDifficulty.CLUB)
    assertNotNull(best)
    assertEquals(Square.fromAlgebraic("d5"), best!!.to)
  }
}
