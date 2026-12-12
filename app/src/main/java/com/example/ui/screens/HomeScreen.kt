package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.AiDifficulty
import com.example.chess.ChessPiece
import com.example.chess.GameMode
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.SidePreference
import com.example.ui.ChessUiState
import com.example.ui.components.BoardPaletteChip
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.theme.BoardPalette

@Composable
fun HomeScreen(
  uiState: ChessUiState,
  onResumeMatch: () -> Unit,
  onStartAiMatch: () -> Unit,
  onStartLocalMatch: () -> Unit,
  onSelectDifficulty: (AiDifficulty) -> Unit,
  onSelectSide: (SidePreference) -> Unit,
  onSelectPalette: (BoardPalette) -> Unit,
  onOpenSettings: () -> Unit,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors =
            listOf(
              MaterialTheme.colorScheme.background,
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            )
        )
      )
      .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 580.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier
            .size(48.dp)
            .testTag("home_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = stringResource(R.string.action_settings),
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      // Hero Board Banner
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = uiState.boardPalette.frameColor,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(126.dp),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 8
            val cell = size.width / cols
            for (r in 0..3) {
              for (c in 0 until cols) {
                val isLight = (r + c) % 2 == 0
                val sqColor =
                  if (isLight) uiState.boardPalette.lightSquare.copy(alpha = 0.22f)
                  else uiState.boardPalette.darkSquare.copy(alpha = 0.32f)
                drawRect(
                  color = sqColor,
                  topLeft = Offset(c * cell, r * cell),
                  size = Size(cell, cell),
                )
              }
            }
            drawRect(
              brush =
                Brush.horizontalGradient(
                  colors =
                    listOf(
                      primaryColor.copy(alpha = 0.45f),
                      Color.Transparent,
                      secondaryColor.copy(alpha = 0.22f),
                    )
                )
            )
          }

          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "64 Squares.\nPure Tactics.",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFF9F6EE),
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy((-10).dp),
            ) {
              ChessPieceGraphic(
                piece = ChessPiece(PieceColor.BLACK, PieceType.KNIGHT),
                modifier = Modifier.size(64.dp),
              )
              ChessPieceGraphic(
                piece = ChessPiece(PieceColor.WHITE, PieceType.KING),
                modifier = Modifier.size(72.dp),
              )
            }
          }
        }
      }

      // Resume Match Card (when active)
      if (uiState.hasActiveMatch && !uiState.status.isTerminal) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          tonalElevation = 2.dp,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .testTag("resume_match_card")
            .clickable(onClick = onResumeMatch),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.resume_game),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              val modeLabel =
                if (uiState.mode == GameMode.VS_AI) stringResource(R.string.mode_ai_title)
                else stringResource(R.string.mode_local_title)
              Text(
                text =
                  "$modeLabel • ${
                    if (uiState.position.sideToMove == PieceColor.WHITE)
                      stringResource(R.string.turn_white)
                    else stringResource(R.string.turn_black)
                  }",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }

      // Play vs AI Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            RoundedCornerShape(20.dp),
          ),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.SmartToy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(R.string.mode_ai_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.mode_ai_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = stringResource(R.string.difficulty_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DifficultyPill(
              label = stringResource(R.string.difficulty_casual),
              selected = uiState.setupDifficulty == AiDifficulty.CASUAL,
              onClick = { onSelectDifficulty(AiDifficulty.CASUAL) },
              modifier = Modifier
                .weight(1f)
                .testTag("diff_casual"),
            )
            DifficultyPill(
              label = stringResource(R.string.difficulty_club),
              selected = uiState.setupDifficulty == AiDifficulty.CLUB,
              onClick = { onSelectDifficulty(AiDifficulty.CLUB) },
              modifier = Modifier
                .weight(1f)
                .testTag("diff_club"),
            )
            DifficultyPill(
              label = stringResource(R.string.difficulty_master),
              selected = uiState.setupDifficulty == AiDifficulty.MASTER,
              onClick = { onSelectDifficulty(AiDifficulty.MASTER) },
              modifier = Modifier
                .weight(1f)
                .testTag("diff_master"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = stringResource(R.string.play_as_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            DifficultyPill(
              label = stringResource(R.string.side_white),
              selected = uiState.setupSidePreference == SidePreference.WHITE,
              onClick = { onSelectSide(SidePreference.WHITE) },
              modifier = Modifier
                .weight(1f)
                .testTag("side_white"),
            )
            DifficultyPill(
              label = stringResource(R.string.side_black),
              selected = uiState.setupSidePreference == SidePreference.BLACK,
              onClick = { onSelectSide(SidePreference.BLACK) },
              modifier = Modifier
                .weight(1f)
                .testTag("side_black"),
            )
            DifficultyPill(
              label = stringResource(R.string.side_random),
              selected = uiState.setupSidePreference == SidePreference.RANDOM,
              onClick = { onSelectSide(SidePreference.RANDOM) },
              modifier = Modifier
                .weight(1f)
                .testTag("side_random"),
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = onStartAiMatch,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("start_ai_button"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Text(
              text = stringResource(R.string.start_match),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // Local 2-Player Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            RoundedCornerShape(20.dp),
          ),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Group,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(R.string.mode_local_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.mode_local_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          OutlinedButton(
            onClick = onStartLocalMatch,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("start_local_button"),
          ) {
            Text(
              text = stringResource(R.string.mode_local_title),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      // Quick Board Style Picker
      Column {
        Text(
          text = stringResource(R.string.board_style_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          BoardPaletteChip(
            label = stringResource(R.string.style_tournament),
            palette = BoardPalette.TOURNAMENT,
            selected = uiState.boardPalette == BoardPalette.TOURNAMENT,
            onClick = { onSelectPalette(BoardPalette.TOURNAMENT) },
            modifier = Modifier.weight(1f),
          )
          BoardPaletteChip(
            label = stringResource(R.string.style_walnut),
            palette = BoardPalette.WALNUT,
            selected = uiState.boardPalette == BoardPalette.WALNUT,
            onClick = { onSelectPalette(BoardPalette.WALNUT) },
            modifier = Modifier.weight(1f),
          )
          BoardPaletteChip(
            label = stringResource(R.string.style_slate),
            palette = BoardPalette.SLATE,
            selected = uiState.boardPalette == BoardPalette.SLATE,
            onClick = { onSelectPalette(BoardPalette.SLATE) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun DifficultyPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
    color =
      if (selected) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    shape = RoundedCornerShape(12.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
