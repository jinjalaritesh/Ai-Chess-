package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChessUiRobolectricTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `home screen renders and starts local 2 player match with move and undo`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Crown Chess").assertIsDisplayed()

    composeRule.onNodeWithTag("start_local_button").performClick()
    composeRule.waitForIdle()

    // Initial turn is White to move
    composeRule.onNodeWithText("White to move").assertIsDisplayed()

    // Tap e2 then e4
    composeRule.onNodeWithTag("square_e2").performClick()
    composeRule.onNodeWithTag("square_e4").performClick()
    composeRule.waitForIdle()

    // Turn switches to Black
    composeRule.onNodeWithText("Black to move").assertIsDisplayed()

    // Undo restores White to move
    composeRule.onNodeWithTag("action_undo").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("White to move").assertIsDisplayed()
  }

  @Test
  fun `starting vs ai match opens board and accepts player opening move`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("diff_casual").performClick()
    composeRule.onNodeWithTag("side_white").performClick()
    composeRule.onNodeWithTag("start_ai_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("square_d2").performClick()
    composeRule.onNodeWithTag("square_d4").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("game_status_badge").assertIsDisplayed()
  }
}
