package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chess.GameMode
import com.example.ui.AppScreen
import com.example.ui.ChessViewModel
import com.example.ui.components.GameResultDialog
import com.example.ui.components.PromotionDialog
import com.example.ui.components.ResignConfirmDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CrownChessTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CrownChessTheme {
        CrownChessApp()
      }
    }
  }
}

@Composable
fun CrownChessApp(viewModel: ChessViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Crossfade(targetState = uiState.screen, label = "screen_transition") { screen ->
    when (screen) {
      AppScreen.HOME ->
        HomeScreen(
          uiState = uiState,
          onResumeMatch = viewModel::resumeMatch,
          onStartAiMatch = { viewModel.startNewMatch(GameMode.VS_AI) },
          onStartLocalMatch = { viewModel.startNewMatch(GameMode.LOCAL_MULTIPLAYER) },
          onSelectDifficulty = viewModel::selectSetupDifficulty,
          onSelectSide = viewModel::selectSetupSide,
          onSelectPalette = viewModel::setBoardPalette,
          onOpenSettings = { viewModel.toggleSettingsSheet(true) },
        )
      AppScreen.GAME ->
        GameScreen(
          uiState = uiState,
          onNavigateHome = viewModel::navigateHome,
          onSquareTapped = viewModel::onSquareTapped,
          onUndo = viewModel::undoLastMove,
          onHint = viewModel::requestHint,
          onFlipBoard = viewModel::toggleFlipBoard,
          onResignClick = viewModel::openResignDialog,
          onAgreeDraw = viewModel::agreeToDraw,
          onNewGame = viewModel::restartCurrentMatch,
          onOpenSettings = { viewModel.toggleSettingsSheet(true) },
          onOpenResultDialog = viewModel::openResultDialog,
        )
    }
  }

  uiState.pendingPromotion?.let { pending ->
    PromotionDialog(
      color = pending.color,
      onSelect = viewModel::selectPromotion,
      onDismiss = viewModel::cancelPromotion,
    )
  }

  if (uiState.showResignConfirm) {
    ResignConfirmDialog(
      onConfirm = viewModel::confirmResign,
      onDismiss = viewModel::dismissResignDialog,
    )
  }

  if (uiState.showResultDialog && uiState.status.isTerminal) {
    GameResultDialog(
      status = uiState.status,
      totalMoves = uiState.moveHistory.size,
      onPlayAgain = viewModel::restartCurrentMatch,
      onReviewBoard = viewModel::dismissResultDialog,
    )
  }

  if (uiState.showSettingsSheet) {
    SettingsBottomSheet(
      selectedPalette = uiState.boardPalette,
      showCoordinates = uiState.showCoordinates,
      showLegalMoves = uiState.showLegalMoves,
      autoFlipLocalTwoPlayer = uiState.autoFlipLocalTwoPlayer,
      onSelectPalette = viewModel::setBoardPalette,
      onToggleCoordinates = viewModel::setShowCoordinates,
      onToggleLegalMoves = viewModel::setShowLegalMoves,
      onToggleAutoFlip = viewModel::setAutoFlipLocalTwoPlayer,
      onDismiss = { viewModel.toggleSettingsSheet(false) },
    )
  }
}
