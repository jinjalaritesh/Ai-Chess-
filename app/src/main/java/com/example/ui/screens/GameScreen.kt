package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.AiDifficulty
import com.example.chess.ChessPiece
import com.example.chess.GameMode
import com.example.chess.GameStatus
import com.example.chess.MoveRecord
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.ChessUiState
import com.example.ui.components.ChessBoardView
import com.example.ui.components.ChessPieceGraphic

@Composable
fun GameScreen(
  uiState: ChessUiState,
  onNavigateHome: () -> Unit,
  onSquareTapped: (Square) -> Unit,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onFlipBoard: () -> Unit,
  onResignClick: () -> Unit,
  onAgreeDraw: () -> Unit,
  onNewGame: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenResultDialog: () -> Unit,
) {
  BackHandler(onBack = onNavigateHome)

  val topColor = if (uiState.isBoardFlipped) PieceColor.WHITE else PieceColor.BLACK
  val bottomColor = topColor.opposite()

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    val isWideScreen = maxWidth >= 720.dp && maxWidth > maxHeight

    if (isWideScreen) {
      // Tablet / Landscape split layout
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier
            .weight(1.1f)
            .fillMaxHeight(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          PlayerBanner(
            color = topColor,
            uiState = uiState,
            modifier = Modifier.widthIn(max = 520.dp),
          )
          Spacer(modifier = Modifier.height(8.dp))
          ChessBoardView(
            position = uiState.position,
            palette = uiState.boardPalette,
            isFlipped = uiState.isBoardFlipped,
            selectedSquare = uiState.selectedSquare,
            highlightedTargets = uiState.highlightedTargets,
            captureTargets = uiState.captureTargets,
            lastMove = uiState.lastMove,
            hintMove = uiState.hintMove,
            kingInCheckSquare = uiState.kingInCheckSquare,
            showCoordinates = uiState.showCoordinates,
            showLegalMoves = uiState.showLegalMoves,
            onSquareTapped = onSquareTapped,
            modifier = Modifier
              .weight(1f, fill = false)
              .widthIn(max = 520.dp),
          )
          Spacer(modifier = Modifier.height(8.dp))
          PlayerBanner(
            color = bottomColor,
            uiState = uiState,
            modifier = Modifier.widthIn(max = 520.dp),
          )
        }

        Column(
          modifier = Modifier
            .weight(0.9f)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GameTopBar(
            uiState = uiState,
            onNavigateHome = onNavigateHome,
            onOpenSettings = onOpenSettings,
            onOpenResultDialog = onOpenResultDialog,
          )
          VerticalMoveHistoryPanel(
            moves = uiState.moveHistory,
            modifier = Modifier.weight(1f),
          )
          GameActionBar(
            uiState = uiState,
            onUndo = onUndo,
            onHint = onHint,
            onFlipBoard = onFlipBoard,
            onResignClick = onResignClick,
            onAgreeDraw = onAgreeDraw,
            onNewGame = onNewGame,
          )
        }
      }
    } else {
      // Portrait Handheld Layout
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        GameTopBar(
          uiState = uiState,
          onNavigateHome = onNavigateHome,
          onOpenSettings = onOpenSettings,
          onOpenResultDialog = onOpenResultDialog,
          modifier = Modifier.widthIn(max = 560.dp),
        )

        Spacer(modifier = Modifier.height(4.dp))

        MoveHistoryStrip(
          moves = uiState.moveHistory,
          modifier = Modifier.widthIn(max = 560.dp),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .widthIn(max = 560.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          PlayerBanner(color = topColor, uiState = uiState)
          Spacer(modifier = Modifier.height(8.dp))
          ChessBoardView(
            position = uiState.position,
            palette = uiState.boardPalette,
            isFlipped = uiState.isBoardFlipped,
            selectedSquare = uiState.selectedSquare,
            highlightedTargets = uiState.highlightedTargets,
            captureTargets = uiState.captureTargets,
            lastMove = uiState.lastMove,
            hintMove = uiState.hintMove,
            kingInCheckSquare = uiState.kingInCheckSquare,
            showCoordinates = uiState.showCoordinates,
            showLegalMoves = uiState.showLegalMoves,
            onSquareTapped = onSquareTapped,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(8.dp))
          PlayerBanner(color = bottomColor, uiState = uiState)
        }

        Spacer(modifier = Modifier.height(8.dp))

        GameActionBar(
          uiState = uiState,
          onUndo = onUndo,
          onHint = onHint,
          onFlipBoard = onFlipBoard,
          onResignClick = onResignClick,
          onAgreeDraw = onAgreeDraw,
          onNewGame = onNewGame,
          modifier = Modifier.widthIn(max = 560.dp),
        )
      }
    }
  }
}

@Composable
private fun GameTopBar(
  uiState: ChessUiState,
  onNavigateHome: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenResultDialog: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onNavigateHome,
        modifier = Modifier
          .size(48.dp)
          .testTag("game_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(R.string.action_back),
        )
      }
      Column {
        val title =
          if (uiState.mode == GameMode.VS_AI) {
            val diffName =
              when (uiState.activeDifficulty) {
                AiDifficulty.CASUAL -> stringResource(R.string.difficulty_casual)
                AiDifficulty.CLUB -> stringResource(R.string.difficulty_club)
                AiDifficulty.MASTER -> stringResource(R.string.difficulty_master)
              }
            "${stringResource(R.string.mode_ai_title)} • $diffName"
          } else {
            stringResource(R.string.mode_local_title)
          }
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      StatusBadge(uiState = uiState, onClick = onOpenResultDialog)
      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier
          .size(48.dp)
          .testTag("game_settings_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Settings,
          contentDescription = stringResource(R.string.action_settings),
        )
      }
    }
  }
}

@Composable
private fun StatusBadge(
  uiState: ChessUiState,
  onClick: () -> Unit,
) {
  val status = uiState.status
  val (label, bg, fg) =
    when {
      uiState.isAiThinking ->
        Triple(
          stringResource(R.string.ai_thinking),
          MaterialTheme.colorScheme.secondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
        )
      status is GameStatus.Ongoing && status.inCheck ->
        Triple(
          stringResource(R.string.check_badge),
          MaterialTheme.colorScheme.error,
          MaterialTheme.colorScheme.onError,
        )
      status.isTerminal ->
        Triple(
          stringResource(R.string.new_game),
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
        )
      else ->
        Triple(
          if (uiState.position.sideToMove == PieceColor.WHITE) stringResource(R.string.turn_white)
          else stringResource(R.string.turn_black),
          MaterialTheme.colorScheme.surfaceVariant,
          MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = bg,
    modifier = Modifier
      .clip(RoundedCornerShape(999.dp))
      .then(if (status.isTerminal) Modifier.clickable(onClick = onClick) else Modifier)
      .testTag("game_status_badge"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (uiState.isAiThinking) {
        CircularProgressIndicator(
          modifier = Modifier.size(12.dp),
          strokeWidth = 2.dp,
          color = fg,
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PlayerBanner(
  color: PieceColor,
  uiState: ChessUiState,
  modifier: Modifier = Modifier,
) {
  val isTurn = !uiState.status.isTerminal && uiState.position.sideToMove == color
  val playerName =
    when (uiState.mode) {
      GameMode.VS_AI ->
        if (color == uiState.humanSide) stringResource(R.string.player_you)
        else stringResource(R.string.player_ai)
      GameMode.LOCAL_MULTIPLAYER ->
        if (color == PieceColor.WHITE) stringResource(R.string.player_white)
        else stringResource(R.string.player_black)
    }

  val captured = if (color == PieceColor.WHITE) uiState.capturedByWhite else uiState.capturedByBlack
  val advantage =
    if (color == PieceColor.WHITE) uiState.whiteMaterialAdvantage
    else -uiState.whiteMaterialAdvantage

  Surface(
    shape = RoundedCornerShape(14.dp),
    color =
      if (isTurn) MaterialTheme.colorScheme.surface
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    tonalElevation = if (isTurn) 3.dp else 0.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
      ) {
        ChessPieceGraphic(
          piece = ChessPiece(color, PieceType.KING),
          modifier = Modifier.size(26.dp),
        )
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = playerName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          AnimatedVisibility(visible = isTurn) {
            Box(
              modifier = Modifier
                .padding(start = 8.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
            )
          }
        }

        if (captured.isNotEmpty() || advantage > 0) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp),
          ) {
            captured.take(12).forEach { capPiece ->
              ChessPieceGraphic(
                piece = capPiece,
                modifier = Modifier.size(16.dp),
              )
            }
            if (advantage > 0) {
              Text(
                text = " +$advantage",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MoveHistoryStrip(
  moves: List<MoveRecord>,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val pairs = moves.chunked(2)

  LaunchedEffect(pairs.size) {
    if (pairs.isNotEmpty()) {
      listState.animateScrollToItem(pairs.lastIndex)
    }
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    modifier = modifier
      .fillMaxWidth()
      .height(38.dp),
  ) {
    if (pairs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = stringResource(R.string.move_history_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyRow(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        itemsIndexed(pairs) { index, pair ->
          val whiteSan = pair[0].san
          val blackSan = pair.getOrNull(1)?.san
          val isLatest = index == pairs.lastIndex
          Surface(
            shape = RoundedCornerShape(8.dp),
            color =
              if (isLatest) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
          ) {
            Text(
              text =
                if (blackSan != null) "${index + 1}. $whiteSan $blackSan"
                else "${index + 1}. $whiteSan",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun VerticalMoveHistoryPanel(
  moves: List<MoveRecord>,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val pairs = moves.chunked(2)

  LaunchedEffect(pairs.size) {
    if (pairs.isNotEmpty()) {
      listState.animateScrollToItem(pairs.lastIndex)
    }
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    if (pairs.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.move_history_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        itemsIndexed(pairs) { index, pair ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(
                if (index == pairs.lastIndex)
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
              )
              .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "${index + 1}.",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.width(32.dp),
            )
            Text(
              text = pair[0].san,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = pair.getOrNull(1)?.san ?: "",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GameActionBar(
  uiState: ChessUiState,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onFlipBoard: () -> Unit,
  onResignClick: () -> Unit,
  onAgreeDraw: () -> Unit,
  onNewGame: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ActionChipButton(
        icon = Icons.AutoMirrored.Filled.Undo,
        label = stringResource(R.string.action_undo),
        enabled = uiState.canUndo,
        onClick = onUndo,
        modifier = Modifier
          .weight(1f)
          .testTag("action_undo"),
      )

      ActionChipButton(
        icon = Icons.Filled.Lightbulb,
        label = stringResource(R.string.action_hint),
        enabled = !uiState.status.isTerminal && !uiState.isAiThinking,
        onClick = onHint,
        modifier = Modifier
          .weight(1f)
          .testTag("action_hint"),
      )

      ActionChipButton(
        icon = Icons.Filled.SwapVert,
        label = stringResource(R.string.action_flip),
        enabled = true,
        onClick = onFlipBoard,
        modifier = Modifier
          .weight(1f)
          .testTag("action_flip"),
      )

      if (uiState.status.isTerminal) {
        ActionChipButton(
          icon = Icons.Filled.Refresh,
          label = stringResource(R.string.new_game),
          enabled = true,
          onClick = onNewGame,
          modifier = Modifier
            .weight(1f)
            .testTag("action_new_game"),
        )
      } else if (uiState.mode == GameMode.LOCAL_MULTIPLAYER) {
        ActionChipButton(
          icon = Icons.Filled.Handshake,
          label = stringResource(R.string.action_draw),
          enabled = uiState.moveHistory.isNotEmpty(),
          onClick = onAgreeDraw,
          modifier = Modifier
            .weight(1f)
            .testTag("action_draw"),
        )
        ActionChipButton(
          icon = Icons.Filled.Flag,
          label = stringResource(R.string.action_resign),
          enabled = true,
          onClick = onResignClick,
          modifier = Modifier
            .weight(1f)
            .testTag("action_resign"),
        )
      } else {
        ActionChipButton(
          icon = Icons.Filled.Flag,
          label = stringResource(R.string.action_resign),
          enabled = !uiState.isAiThinking,
          onClick = onResignClick,
          modifier = Modifier
            .weight(1f)
            .testTag("action_resign"),
        )
      }
    }
  }
}

@Composable
private fun ActionChipButton(
  icon: ImageVector,
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tint =
    if (enabled) MaterialTheme.colorScheme.onSurface
    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

  Column(
    modifier = modifier
      .height(52.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 4.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
