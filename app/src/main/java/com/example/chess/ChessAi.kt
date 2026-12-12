package com.example.chess

import kotlin.coroutines.coroutineContext
import kotlin.random.Random
import kotlinx.coroutines.ensureActive

object ChessAi {

  private const val MATE_SCORE = 100_000
  private const val INF = 1_000_000

  // Piece-Square Tables from White's perspective (row 0 = rank 8, row 7 = rank 1)
  private val PAWN_PST =
    intArrayOf(
      0, 0, 0, 0, 0, 0, 0, 0,
      50, 50, 50, 50, 50, 50, 50, 50,
      10, 10, 20, 30, 30, 20, 10, 10,
      5, 5, 10, 27, 27, 10, 5, 5,
      0, 0, 0, 24, 24, 0, 0, 0,
      5, -5, -10, 0, 0, -10, -5, 5,
      5, 10, 10, -22, -22, 10, 10, 5,
      0, 0, 0, 0, 0, 0, 0, 0,
    )

  private val KNIGHT_PST =
    intArrayOf(
      -50, -40, -30, -30, -30, -30, -40, -50,
      -40, -20, 0, 0, 0, 0, -20, -40,
      -30, 0, 10, 15, 15, 10, 0, -30,
      -30, 5, 15, 20, 20, 15, 5, -30,
      -30, 0, 15, 20, 20, 15, 0, -30,
      -30, 5, 10, 15, 15, 10, 5, -30,
      -40, -20, 0, 5, 5, 0, -20, -40,
      -50, -40, -30, -30, -30, -30, -40, -50,
    )

  private val BISHOP_PST =
    intArrayOf(
      -20, -10, -10, -10, -10, -10, -10, -20,
      -10, 0, 0, 0, 0, 0, 0, -10,
      -10, 0, 5, 10, 10, 5, 0, -10,
      -10, 5, 5, 10, 10, 5, 5, -10,
      -10, 0, 10, 10, 10, 10, 0, -10,
      -10, 10, 10, 10, 10, 10, 10, -10,
      -10, 5, 0, 0, 0, 0, 5, -10,
      -20, -10, -10, -10, -10, -10, -10, -20,
    )

  private val ROOK_PST =
    intArrayOf(
      0, 0, 0, 0, 0, 0, 0, 0,
      5, 10, 10, 10, 10, 10, 10, 5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      0, 0, 0, 5, 5, 0, 0, 0,
    )

  private val QUEEN_PST =
    intArrayOf(
      -20, -10, -10, -5, -5, -10, -10, -20,
      -10, 0, 0, 0, 0, 0, 0, -10,
      -10, 0, 5, 5, 5, 5, 0, -10,
      -5, 0, 5, 5, 5, 5, 0, -5,
      0, 0, 5, 5, 5, 5, 0, -5,
      -10, 5, 5, 5, 5, 5, 0, -10,
      -10, 0, 5, 0, 0, 0, 0, -10,
      -20, -10, -10, -5, -5, -10, -10, -20,
    )

  private val KING_MID_PST =
    intArrayOf(
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -20, -30, -30, -40, -40, -30, -30, -20,
      -10, -20, -20, -20, -20, -20, -20, -10,
      20, 20, 0, 0, 0, 0, 20, 20,
      20, 30, 10, 0, 0, 10, 30, 20,
    )

  private val KING_END_PST =
    intArrayOf(
      -50, -40, -30, -20, -20, -30, -40, -50,
      -30, -20, -10, 0, 0, -10, -20, -30,
      -30, -10, 20, 30, 30, 20, -10, -30,
      -30, -10, 30, 40, 40, 30, -10, -30,
      -30, -10, 30, 40, 40, 30, -10, -30,
      -30, -10, 20, 30, 30, 20, -10, -30,
      -30, -30, 0, 0, 0, 0, -30, -30,
      -50, -30, -30, -30, -30, -30, -30, -50,
    )

  suspend fun findBestMove(
    position: ChessPosition,
    difficulty: AiDifficulty,
    timeLimitMs: Long = 1400L,
  ): ChessMove? {
    val legal = orderMoves(position, ChessEngine.legalMoves(position))
    if (legal.isEmpty()) return null
    if (legal.size == 1) return legal[0]

    val deadline = System.currentTimeMillis() + timeLimitMs
    val maxDepth = difficulty.searchDepth
    val window = difficulty.randomnessWindow

    if (window > 0 && maxDepth <= 2) {
      // Casual mode: score each move independently so we can pick naturally within randomnessWindow
      val scored =
        legal.map { move ->
          coroutineContext.ensureActive()
          val next = ChessEngine.applyMove(position, move)
          val score = -negamax(next, maxDepth - 1, -INF, INF, ply = 1, deadline = deadline)
          move to score
        }
      val topScore = scored.maxOf { it.second }
      val nearTop = scored.filter { it.second >= topScore - window }
      return nearTop[Random.nextInt(nearTop.size)].first
    }

    // Iterative deepening with aspiration/alpha-beta; move ordering retains bestMove from prior depth
    var bestMoveOverall: ChessMove = legal.first()
    var orderedRoot = legal

    for (depth in 1..maxDepth) {
      coroutineContext.ensureActive()
      var alpha = -INF
      val beta = INF
      var bestMoveThisDepth: ChessMove? = null
      var bestScoreThisDepth = -INF
      val scoredMoves = mutableListOf<Pair<ChessMove, Int>>()
      var completed = true

      for (move in orderedRoot) {
        if (depth > 1 && System.currentTimeMillis() > deadline) {
          completed = false
          break
        }
        val next = ChessEngine.applyMove(position, move)
        val score = -negamax(next, depth - 1, -beta, -alpha, ply = 1, deadline = deadline)
        scoredMoves.add(move to score)
        if (score > bestScoreThisDepth) {
          bestScoreThisDepth = score
          bestMoveThisDepth = move
        }
        if (score > alpha) {
          alpha = score
        }
      }

      if (completed && bestMoveThisDepth != null) {
        bestMoveOverall = bestMoveThisDepth
        orderedRoot =
          listOf(bestMoveThisDepth) +
            scoredMoves
              .filter { it.first != bestMoveThisDepth }
              .sortedByDescending { it.second }
              .map { it.first }
        // Early exit if a forced mate is found
        if (bestScoreThisDepth >= MATE_SCORE - 50) break
      } else {
        break
      }
    }

    return bestMoveOverall
  }

  private suspend fun negamax(
    position: ChessPosition,
    depth: Int,
    alphaInit: Int,
    beta: Int,
    ply: Int,
    deadline: Long,
  ): Int {
    coroutineContext.ensureActive()

    if (depth <= 0 || System.currentTimeMillis() > deadline) {
      return quiescence(position, alphaInit, beta, qDepth = 3)
    }

    val moves = orderMoves(position, ChessEngine.legalMoves(position))
    if (moves.isEmpty()) {
      return if (ChessEngine.isInCheck(position, position.sideToMove)) {
        -MATE_SCORE + ply
      } else {
        0 // Stalemate
      }
    }

    if (position.halfMoveClock >= 100 || ChessEngine.hasInsufficientMaterial(position)) {
      return 0
    }

    var alpha = alphaInit
    var best = -INF

    for (move in moves) {
      val next = ChessEngine.applyMove(position, move)
      val score = -negamax(next, depth - 1, -beta, -alpha, ply + 1, deadline)
      if (score > best) best = score
      if (best > alpha) alpha = best
      if (alpha >= beta) break
    }
    return best
  }

  private fun quiescence(
    position: ChessPosition,
    alphaInit: Int,
    beta: Int,
    qDepth: Int,
  ): Int {
    val standPat = evaluate(position)
    if (qDepth <= 0 || standPat >= beta) return standPat

    var alpha = if (standPat > alphaInit) standPat else alphaInit
    var best = standPat

    val tacticalMoves =
      orderMoves(
        position,
        ChessEngine.legalMoves(position).filter {
          it.capturedPiece != null || it.isEnPassant || it.promotion != null
        },
      )

    for (move in tacticalMoves) {
      val next = ChessEngine.applyMove(position, move)
      val score = -quiescence(next, -beta, -alpha, qDepth - 1)
      if (score > best) best = score
      if (best >= beta) return best
      if (best > alpha) alpha = best
    }
    return best
  }

  fun evaluate(position: ChessPosition): Int {
    var whiteMaterial = 0
    var blackMaterial = 0
    var whitePos = 0
    var blackPos = 0

    var nonPawnMaterial = 0
    for (i in 0..63) {
      val p = position.pieces[i] ?: continue
      if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
        nonPawnMaterial += p.type.value
      }
    }
    val isEndgame = nonPawnMaterial <= 2600

    for (r in 0..7) {
      for (c in 0..7) {
        val p = position.pieceAt(r, c) ?: continue
        val pstIdx = if (p.color == PieceColor.WHITE) r * 8 + c else (7 - r) * 8 + c
        val pstBonus =
          when (p.type) {
            PieceType.PAWN -> PAWN_PST[pstIdx]
            PieceType.KNIGHT -> KNIGHT_PST[pstIdx]
            PieceType.BISHOP -> BISHOP_PST[pstIdx]
            PieceType.ROOK -> ROOK_PST[pstIdx]
            PieceType.QUEEN -> QUEEN_PST[pstIdx]
            PieceType.KING -> if (isEndgame) KING_END_PST[pstIdx] else KING_MID_PST[pstIdx]
          }
        if (p.color == PieceColor.WHITE) {
          whiteMaterial += p.type.value
          whitePos += pstBonus
        } else {
          blackMaterial += p.type.value
          blackPos += pstBonus
        }
      }
    }

    val whitePerspectiveScore = (whiteMaterial + whitePos) - (blackMaterial + blackPos)
    return if (position.sideToMove == PieceColor.WHITE) whitePerspectiveScore
    else -whitePerspectiveScore
  }

  private fun orderMoves(position: ChessPosition, moves: List<ChessMove>): List<ChessMove> {
    if (moves.size <= 1) return moves
    return moves.sortedByDescending { move ->
      var score = 0
      val captured = move.capturedPiece
      if (captured != null) {
        val attackerValue = position.pieceAt(move.from)?.type?.value ?: 100
        score += 10_000 + captured.type.value * 10 - attackerValue
      }
      if (move.promotion != null) {
        score += 9_000 + move.promotion.value
      }
      if (move.isCastleKingSide || move.isCastleQueenSide) {
        score += 450
      }
      val centerDist =
        kotlin.math.abs(move.to.row - 3.5) + kotlin.math.abs(move.to.col - 3.5)
      score += ((7.0 - centerDist) * 8).toInt()
      score
    }
  }
}
