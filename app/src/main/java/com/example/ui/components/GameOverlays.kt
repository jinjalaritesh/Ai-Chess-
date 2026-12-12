package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.chess.ChessPiece
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.ui.theme.BoardPalette

@Composable
fun PromotionDialog(
  color: PieceColor,
  onSelect: (PieceType) -> Unit,
  onDismiss: () -> Unit,
) {
  val choices = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.promotion_title),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          choices.forEach { pieceType ->
            Surface(
              modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(14.dp))
                .testTag("promote_${pieceType.name.lowercase()}")
                .clickable { onSelect(pieceType) },
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(14.dp),
            ) {
              Box(
                modifier = Modifier
                  .padding(8.dp)
                  .semantics { contentDescription = "Promote to ${pieceType.name.lowercase()}" },
                contentAlignment = Alignment.Center,
              ) {
                ChessPieceGraphic(
                  piece = ChessPiece(color, pieceType),
                  modifier = Modifier.size(44.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ResignConfirmDialog(
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.resign_confirm_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.resign_confirm_body),
        style = MaterialTheme.typography.bodyLarge,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        modifier = Modifier.testTag("confirm_resign_button"),
      ) {
        Text(stringResource(R.string.confirm))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_resign_button"),
      ) {
        Text(stringResource(R.string.cancel))
      }
    },
  )
}

@Composable
fun GameResultDialog(
  status: GameStatus,
  totalMoves: Int,
  onPlayAgain: () -> Unit,
  onReviewBoard: () -> Unit,
) {
  val isWin = status is GameStatus.Checkmate || status is GameStatus.Resigned
  val title =
    when (status) {
      is GameStatus.Checkmate ->
        if (status.winner == PieceColor.WHITE) stringResource(R.string.result_checkmate_white)
        else stringResource(R.string.result_checkmate_black)
      is GameStatus.Resigned ->
        if (status.winner == PieceColor.WHITE) stringResource(R.string.result_resign_white)
        else stringResource(R.string.result_resign_black)
      GameStatus.Stalemate -> stringResource(R.string.result_stalemate)
      GameStatus.DrawInsufficientMaterial -> stringResource(R.string.result_insufficient)
      GameStatus.DrawThreefoldRepetition -> stringResource(R.string.result_repetition)
      GameStatus.DrawFiftyMoveRule -> stringResource(R.string.result_fifty_move)
      GameStatus.DrawAgreement -> stringResource(R.string.result_agreement)
      is GameStatus.Ongoing -> ""
    }

  Dialog(onDismissRequest = onReviewBoard) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(
              if (isWin) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.primaryContainer
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isWin) Icons.Filled.EmojiEvents else Icons.Filled.Handshake,
            contentDescription = null,
            tint =
              if (isWin) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(34.dp),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        val fullMoves = (totalMoves + 1) / 2
        Text(
          text = stringResource(R.string.moves_count_format, fullMoves),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = onPlayAgain,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("play_again_button"),
        ) {
          Text(stringResource(R.string.play_again))
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = onReviewBoard,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("review_board_button"),
        ) {
          Text(stringResource(R.string.review_board))
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
  selectedPalette: BoardPalette,
  showCoordinates: Boolean,
  showLegalMoves: Boolean,
  autoFlipLocalTwoPlayer: Boolean,
  onSelectPalette: (BoardPalette) -> Unit,
  onToggleCoordinates: (Boolean) -> Unit,
  onToggleLegalMoves: (Boolean) -> Unit,
  onToggleAutoFlip: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .navigationBarsPadding()
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = stringResource(R.string.action_settings),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.board_style_label),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        BoardPaletteChip(
          label = stringResource(R.string.style_tournament),
          palette = BoardPalette.TOURNAMENT,
          selected = selectedPalette == BoardPalette.TOURNAMENT,
          onClick = { onSelectPalette(BoardPalette.TOURNAMENT) },
          modifier = Modifier
            .weight(1f)
            .testTag("palette_tournament"),
        )
        BoardPaletteChip(
          label = stringResource(R.string.style_walnut),
          palette = BoardPalette.WALNUT,
          selected = selectedPalette == BoardPalette.WALNUT,
          onClick = { onSelectPalette(BoardPalette.WALNUT) },
          modifier = Modifier
            .weight(1f)
            .testTag("palette_walnut"),
        )
        BoardPaletteChip(
          label = stringResource(R.string.style_slate),
          palette = BoardPalette.SLATE,
          selected = selectedPalette == BoardPalette.SLATE,
          onClick = { onSelectPalette(BoardPalette.SLATE) },
          modifier = Modifier
            .weight(1f)
            .testTag("palette_slate"),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
      Spacer(modifier = Modifier.height(8.dp))

      SettingsToggleRow(
        label = stringResource(R.string.show_coords_label),
        checked = showCoordinates,
        onCheckedChange = onToggleCoordinates,
        testTag = "toggle_coordinates",
      )
      SettingsToggleRow(
        label = stringResource(R.string.show_legal_moves_label),
        checked = showLegalMoves,
        onCheckedChange = onToggleLegalMoves,
        testTag = "toggle_legal_moves",
      )
      SettingsToggleRow(
        label = stringResource(R.string.auto_flip_label),
        checked = autoFlipLocalTwoPlayer,
        onCheckedChange = onToggleAutoFlip,
        testTag = "toggle_auto_flip",
      )
    }
  }
}

@Composable
fun BoardPaletteChip(
  label: String,
  palette: BoardPalette,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  val borderWidth = if (selected) 2.dp else 1.dp

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    shape = RoundedCornerShape(14.dp),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(8.dp))
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(palette.lightSquare)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(palette.darkSquare)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(palette.darkSquare)
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(palette.lightSquare)
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun SettingsToggleRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
