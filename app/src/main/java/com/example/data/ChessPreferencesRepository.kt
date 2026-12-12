package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.AiDifficulty
import com.example.chess.SidePreference
import com.example.ui.theme.BoardPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chessDataStore: DataStore<Preferences> by preferencesDataStore(name = "chess_prefs")

data class UserPreferences(
  val boardPalette: BoardPalette = BoardPalette.TOURNAMENT,
  val showCoordinates: Boolean = true,
  val showLegalMoves: Boolean = true,
  val autoFlipLocalTwoPlayer: Boolean = false,
  val defaultDifficulty: AiDifficulty = AiDifficulty.CLUB,
  val defaultSidePreference: SidePreference = SidePreference.WHITE,
)

class ChessPreferencesRepository(private val context: Context) {

  private object Keys {
    val BOARD_PALETTE = stringPreferencesKey("board_palette")
    val SHOW_COORDINATES = booleanPreferencesKey("show_coordinates")
    val SHOW_LEGAL_MOVES = booleanPreferencesKey("show_legal_moves")
    val AUTO_FLIP_2P = booleanPreferencesKey("auto_flip_2p")
    val DEFAULT_DIFFICULTY = stringPreferencesKey("default_difficulty")
    val DEFAULT_SIDE = stringPreferencesKey("default_side")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.chessDataStore.data.map { prefs ->
      UserPreferences(
        boardPalette =
          prefs[Keys.BOARD_PALETTE]?.let { runCatching { BoardPalette.valueOf(it) }.getOrNull() }
            ?: BoardPalette.TOURNAMENT,
        showCoordinates = prefs[Keys.SHOW_COORDINATES] ?: true,
        showLegalMoves = prefs[Keys.SHOW_LEGAL_MOVES] ?: true,
        autoFlipLocalTwoPlayer = prefs[Keys.AUTO_FLIP_2P] ?: false,
        defaultDifficulty =
          prefs[Keys.DEFAULT_DIFFICULTY]?.let {
            runCatching { AiDifficulty.valueOf(it) }.getOrNull()
          } ?: AiDifficulty.CLUB,
        defaultSidePreference =
          prefs[Keys.DEFAULT_SIDE]?.let { runCatching { SidePreference.valueOf(it) }.getOrNull() }
            ?: SidePreference.WHITE,
      )
    }

  suspend fun setBoardPalette(palette: BoardPalette) {
    context.chessDataStore.edit { it[Keys.BOARD_PALETTE] = palette.name }
  }

  suspend fun setShowCoordinates(enabled: Boolean) {
    context.chessDataStore.edit { it[Keys.SHOW_COORDINATES] = enabled }
  }

  suspend fun setShowLegalMoves(enabled: Boolean) {
    context.chessDataStore.edit { it[Keys.SHOW_LEGAL_MOVES] = enabled }
  }

  suspend fun setAutoFlipLocalTwoPlayer(enabled: Boolean) {
    context.chessDataStore.edit { it[Keys.AUTO_FLIP_2P] = enabled }
  }

  suspend fun setDefaultDifficulty(difficulty: AiDifficulty) {
    context.chessDataStore.edit { it[Keys.DEFAULT_DIFFICULTY] = difficulty.name }
  }

  suspend fun setDefaultSidePreference(side: SidePreference) {
    context.chessDataStore.edit { it[Keys.DEFAULT_SIDE] = side.name }
  }
}
