package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.AiDifficulty
import com.example.chess.ChessAi
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.ChessPosition
import com.example.chess.GameMode
import com.example.chess.GameStatus
import com.example.chess.MoveRecord
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.SidePreference
import com.example.chess.Square
import com.example.data.ChessPreferencesRepository
import com.example.ui.theme.BoardPalette
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
  HOME,
  GAME,
}

data class PendingPromotion(
  val from: Square,
  val to: Square,
  val color: PieceColor,
)

private data class GameSnapshot(
  val position: ChessPosition,
  val lastMove: ChessMove?,
  val moveHistory: List<MoveRecord>,
  val capturedByWhite: List<ChessPiece>,
  val capturedByBlack: List<ChessPiece>,
  val positionCounts: Map<String, Int>,
)

data class ChessUiState(
  val screen: AppScreen = AppScreen.HOME,
  val hasActiveMatch: Boolean = false,
  val mode: GameMode = GameMode.VS_AI,
  val setupDifficulty: AiDifficulty = AiDifficulty.CLUB,
  val setupSidePreference: SidePreference = SidePreference.WHITE,
  val activeDifficulty: AiDifficulty = AiDifficulty.CLUB,
  val humanSide: PieceColor = PieceColor.WHITE,
  val position: ChessPosition = ChessPosition.initial(),
  val legalMoves: List<ChessMove> = ChessEngine.legalMoves(ChessPosition.initial()),
  val selectedSquare: Square? = null,
  val highlightedTargets: Set<Square> = emptySet(),
  val captureTargets: Set<Square> = emptySet(),
  val hintMove: ChessMove? = null,
  val lastMove: ChessMove? = null,
  val moveHistory: List<MoveRecord> = emptyList(),
  val capturedByWhite: List<ChessPiece> = emptyList(),
  val capturedByBlack: List<ChessPiece> = emptyList(),
  val status: GameStatus = GameStatus.Ongoing(inCheck = false),
  val isBoardFlipped: Boolean = false,
  val isAiThinking: Boolean = false,
  val canUndo: Boolean = false,
  val pendingPromotion: PendingPromotion? = null,
  val showSettingsSheet: Boolean = false,
  val showResignConfirm: Boolean = false,
  val showResultDialog: Boolean = false,
  val boardPalette: BoardPalette = BoardPalette.TOURNAMENT,
  val showCoordinates: Boolean = true,
  val showLegalMoves: Boolean = true,
  val autoFlipLocalTwoPlayer: Boolean = false,
) {
  val whiteMaterialAdvantage: Int
    get() {
      val whiteCapturedValue = capturedByWhite.sumOf { it.type.value }
      val blackCapturedValue = capturedByBlack.sumOf { it.type.value }
      return (whiteCapturedValue - blackCapturedValue) / 100
    }

  val kingInCheckSquare: Square?
    get() {
      val s = status
      if (s is GameStatus.Ongoing && s.inCheck) {
        return ChessEngine.findKing(position, position.sideToMove)
      }
      if (s is GameStatus.Checkmate) {
        return ChessEngine.findKing(position, s.winner.opposite())
      }
      return null
    }
}

class ChessViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = ChessPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(ChessUiState())
  val uiState: StateFlow<ChessUiState> = _uiState.asStateFlow()

  private var undoStack: MutableList<GameSnapshot> = mutableListOf()
  private var positionCounts: MutableMap<String, Int> = mutableMapOf()
  private var aiJob: Job? = null
  private var hintJob: Job? = null

  init {
    viewModelScope.launch {
      prefsRepo.preferencesFlow.collect { prefs ->
        _uiState.update { state ->
          state.copy(
            boardPalette = prefs.boardPalette,
            showCoordinates = prefs.showCoordinates,
            showLegalMoves = prefs.showLegalMoves,
            autoFlipLocalTwoPlayer = prefs.autoFlipLocalTwoPlayer,
            setupDifficulty = prefs.defaultDifficulty,
            setupSidePreference = prefs.defaultSidePreference,
          )
        }
      }
    }
  }

  fun selectSetupDifficulty(difficulty: AiDifficulty) {
    _uiState.update { it.copy(setupDifficulty = difficulty) }
    viewModelScope.launch { prefsRepo.setDefaultDifficulty(difficulty) }
  }

  fun selectSetupSide(side: SidePreference) {
    _uiState.update { it.copy(setupSidePreference = side) }
    viewModelScope.launch { prefsRepo.setDefaultSidePreference(side) }
  }

  fun startNewMatch(mode: GameMode) {
    aiJob?.cancel()
    hintJob?.cancel()

    val current = _uiState.value
    val humanColor =
      when (mode) {
        GameMode.LOCAL_MULTIPLAYER -> PieceColor.WHITE
        GameMode.VS_AI ->
          when (current.setupSidePreference) {
            SidePreference.WHITE -> PieceColor.WHITE
            SidePreference.BLACK -> PieceColor.BLACK
            SidePreference.RANDOM ->
              if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
          }
      }

    val initialPos = ChessPosition.initial()
    val initialLegal = ChessEngine.legalMoves(initialPos)
    undoStack = mutableListOf()
    positionCounts = mutableMapOf(initialPos.repetitionKey to 1)

    _uiState.update {
      it.copy(
        screen = AppScreen.GAME,
        hasActiveMatch = true,
        mode = mode,
        activeDifficulty = current.setupDifficulty,
        humanSide = humanColor,
        position = initialPos,
        legalMoves = initialLegal,
        selectedSquare = null,
        highlightedTargets = emptySet(),
        captureTargets = emptySet(),
        hintMove = null,
        lastMove = null,
        moveHistory = emptyList(),
        capturedByWhite = emptyList(),
        capturedByBlack = emptyList(),
        status = GameStatus.Ongoing(inCheck = false),
        isBoardFlipped = (mode == GameMode.VS_AI && humanColor == PieceColor.BLACK),
        isAiThinking = false,
        canUndo = false,
        pendingPromotion = null,
        showResignConfirm = false,
        showResultDialog = false,
      )
    }

    if (mode == GameMode.VS_AI && humanColor == PieceColor.BLACK) {
      triggerAiMove()
    }
  }

  fun restartCurrentMatch() {
    startNewMatch(_uiState.value.mode)
  }

  fun resumeMatch() {
    if (_uiState.value.hasActiveMatch) {
      _uiState.update { it.copy(screen = AppScreen.GAME) }
    }
  }

  fun navigateHome() {
    _uiState.update {
      it.copy(
        screen = AppScreen.HOME,
        pendingPromotion = null,
        showSettingsSheet = false,
        showResignConfirm = false,
      )
    }
  }

  fun onSquareTapped(square: Square) {
    val state = _uiState.value
    if (state.status.isTerminal || state.isAiThinking || state.pendingPromotion != null) return
    if (state.mode == GameMode.VS_AI && state.position.sideToMove != state.humanSide) return

    val selected = state.selectedSquare
    if (selected != null) {
      if (selected == square) {
        clearSelection()
        return
      }

      val matchingMoves = state.legalMoves.filter { it.from == selected && it.to == square }
      if (matchingMoves.isNotEmpty()) {
        if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
          _uiState.update {
            it.copy(
              pendingPromotion =
                PendingPromotion(
                  from = selected,
                  to = square,
                  color = state.position.sideToMove,
                )
            )
          }
        } else {
          executeMove(matchingMoves.first())
        }
        return
      }
    }

    // Select a piece of the side to move
    val piece = state.position.pieceAt(square)
    if (piece != null && piece.color == state.position.sideToMove) {
      val pieceMoves = state.legalMoves.filter { it.from == square }
      val targets = pieceMoves.map { it.to }.toSet()
      val captures =
        pieceMoves
          .filter { it.capturedPiece != null || it.isEnPassant }
          .map { it.to }
          .toSet()
      _uiState.update {
        it.copy(
          selectedSquare = square,
          highlightedTargets = targets,
          captureTargets = captures,
        )
      }
    } else {
      clearSelection()
    }
  }

  fun selectPromotion(pieceType: PieceType) {
    val state = _uiState.value
    val pending = state.pendingPromotion ?: return
    val move =
      state.legalMoves.firstOrNull {
        it.from == pending.from && it.to == pending.to && it.promotion == pieceType
      }
    _uiState.update { it.copy(pendingPromotion = null) }
    if (move != null) {
      executeMove(move)
    }
  }

  fun cancelPromotion() {
    _uiState.update { it.copy(pendingPromotion = null) }
  }

  private fun clearSelection() {
    _uiState.update {
      it.copy(
        selectedSquare = null,
        highlightedTargets = emptySet(),
        captureTargets = emptySet(),
      )
    }
  }

  private fun executeMove(move: ChessMove) {
    hintJob?.cancel()
    val state = _uiState.value
    val before = state.position
    val movedPiece = before.pieceAt(move.from) ?: return

    // Save snapshot for Undo
    undoStack.add(
      GameSnapshot(
        position = before,
        lastMove = state.lastMove,
        moveHistory = state.moveHistory,
        capturedByWhite = state.capturedByWhite,
        capturedByBlack = state.capturedByBlack,
        positionCounts = positionCounts.toMap(),
      )
    )

    val after = ChessEngine.applyMove(before, move)
    val nextCount = (positionCounts[after.repetitionKey] ?: 0) + 1
    positionCounts[after.repetitionKey] = nextCount

    val nextLegal = ChessEngine.legalMoves(after)
    val san = ChessEngine.computeSan(before, move, after, nextLegal)
    val record =
      MoveRecord(
        move = move,
        san = san,
        movedPiece = movedPiece,
        moveNumber = before.fullMoveNumber,
      )

    val newCapturedByWhite =
      if (move.capturedPiece != null && movedPiece.color == PieceColor.WHITE) {
        (state.capturedByWhite + move.capturedPiece).sortedByDescending { it.type.value }
      } else {
        state.capturedByWhite
      }
    val newCapturedByBlack =
      if (move.capturedPiece != null && movedPiece.color == PieceColor.BLACK) {
        (state.capturedByBlack + move.capturedPiece).sortedByDescending { it.type.value }
      } else {
        state.capturedByBlack
      }

    val nextStatus = ChessEngine.evaluateStatus(after, positionCounts, nextLegal)
    val shouldAutoFlip =
      state.mode == GameMode.LOCAL_MULTIPLAYER &&
        state.autoFlipLocalTwoPlayer &&
        !nextStatus.isTerminal
    val nextFlipped =
      if (shouldAutoFlip) after.sideToMove == PieceColor.BLACK else state.isBoardFlipped

    _uiState.update {
      it.copy(
        position = after,
        legalMoves = nextLegal,
        selectedSquare = null,
        highlightedTargets = emptySet(),
        captureTargets = emptySet(),
        hintMove = null,
        lastMove = move,
        moveHistory = state.moveHistory + record,
        capturedByWhite = newCapturedByWhite,
        capturedByBlack = newCapturedByBlack,
        status = nextStatus,
        isBoardFlipped = nextFlipped,
        canUndo = undoStack.isNotEmpty(),
        showResultDialog = nextStatus.isTerminal,
      )
    }

    if (!nextStatus.isTerminal && state.mode == GameMode.VS_AI && after.sideToMove != state.humanSide) {
      triggerAiMove()
    }
  }

  private fun triggerAiMove() {
    aiJob?.cancel()
    val state = _uiState.value
    val positionToSearch = state.position
    val difficulty = state.activeDifficulty

    _uiState.update { it.copy(isAiThinking = true) }

    aiJob =
      viewModelScope.launch {
        val startedAt = System.currentTimeMillis()
        val bestMove =
          withContext(Dispatchers.Default) {
            ChessAi.findBestMove(positionToSearch, difficulty)
          }
        // Keep a brief natural cadence so AI moves feel readable rather than jarring
        val elapsed = System.currentTimeMillis() - startedAt
        if (elapsed < 220L) {
          delay(220L - elapsed)
        }
        _uiState.update { it.copy(isAiThinking = false) }
        if (bestMove != null && _uiState.value.position == positionToSearch && !_uiState.value.status.isTerminal) {
          executeMove(bestMove)
        }
      }
  }

  fun undoLastMove() {
    val state = _uiState.value
    if (undoStack.isEmpty()) return

    aiJob?.cancel()
    hintJob?.cancel()

    val stepsToPop =
      if (state.mode == GameMode.VS_AI) {
        if (state.isAiThinking || state.position.sideToMove != state.humanSide) {
          1
        } else {
          minOf(2, undoStack.size)
        }
      } else {
        1
      }

    var targetSnapshot: GameSnapshot? = null
    repeat(stepsToPop) {
      if (undoStack.isNotEmpty()) {
        targetSnapshot = undoStack.removeAt(undoStack.lastIndex)
      }
    }

    val snapshot = targetSnapshot ?: return
    positionCounts = snapshot.positionCounts.toMutableMap()
    val legal = ChessEngine.legalMoves(snapshot.position)
    val status = ChessEngine.evaluateStatus(snapshot.position, positionCounts, legal)
    val nextFlipped =
      if (state.mode == GameMode.LOCAL_MULTIPLAYER && state.autoFlipLocalTwoPlayer) {
        snapshot.position.sideToMove == PieceColor.BLACK
      } else {
        state.isBoardFlipped
      }

    _uiState.update {
      it.copy(
        position = snapshot.position,
        legalMoves = legal,
        selectedSquare = null,
        highlightedTargets = emptySet(),
        captureTargets = emptySet(),
        hintMove = null,
        lastMove = snapshot.lastMove,
        moveHistory = snapshot.moveHistory,
        capturedByWhite = snapshot.capturedByWhite,
        capturedByBlack = snapshot.capturedByBlack,
        status = status,
        isBoardFlipped = nextFlipped,
        isAiThinking = false,
        canUndo = undoStack.isNotEmpty(),
        pendingPromotion = null,
        showResultDialog = false,
      )
    }
  }

  fun requestHint() {
    val state = _uiState.value
    if (state.status.isTerminal || state.isAiThinking) return
    if (state.mode == GameMode.VS_AI && state.position.sideToMove != state.humanSide) return

    hintJob?.cancel()
    val pos = state.position
    hintJob =
      viewModelScope.launch {
        val hint =
          withContext(Dispatchers.Default) {
            ChessAi.findBestMove(pos, AiDifficulty.CLUB, timeLimitMs = 650L)
          }
        if (hint != null && _uiState.value.position == pos) {
          _uiState.update { it.copy(hintMove = hint) }
        }
      }
  }

  fun toggleFlipBoard() {
    _uiState.update { it.copy(isBoardFlipped = !it.isBoardFlipped) }
  }

  fun openResignDialog() {
    if (!_uiState.value.status.isTerminal) {
      _uiState.update { it.copy(showResignConfirm = true) }
    }
  }

  fun dismissResignDialog() {
    _uiState.update { it.copy(showResignConfirm = false) }
  }

  fun confirmResign() {
    aiJob?.cancel()
    hintJob?.cancel()
    val state = _uiState.value
    val loser =
      if (state.mode == GameMode.VS_AI) state.humanSide else state.position.sideToMove
    _uiState.update {
      it.copy(
        status = GameStatus.Resigned(winner = loser.opposite()),
        isAiThinking = false,
        showResignConfirm = false,
        showResultDialog = true,
      )
    }
  }

  fun agreeToDraw() {
    val state = _uiState.value
    if (state.status.isTerminal || state.mode != GameMode.LOCAL_MULTIPLAYER) return
    _uiState.update {
      it.copy(
        status = GameStatus.DrawAgreement,
        showResultDialog = true,
      )
    }
  }

  fun dismissResultDialog() {
    _uiState.update { it.copy(showResultDialog = false) }
  }

  fun openResultDialog() {
    if (_uiState.value.status.isTerminal) {
      _uiState.update { it.copy(showResultDialog = true) }
    }
  }

  fun toggleSettingsSheet(show: Boolean) {
    _uiState.update { it.copy(showSettingsSheet = show) }
  }

  fun setBoardPalette(palette: BoardPalette) {
    viewModelScope.launch { prefsRepo.setBoardPalette(palette) }
  }

  fun setShowCoordinates(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setShowCoordinates(enabled) }
  }

  fun setShowLegalMoves(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setShowLegalMoves(enabled) }
  }

  fun setAutoFlipLocalTwoPlayer(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAutoFlipLocalTwoPlayer(enabled) }
  }
}
