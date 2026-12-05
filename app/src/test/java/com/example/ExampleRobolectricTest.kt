package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.game.Direction
import com.example.game.GameScreenState
import com.example.game.HighScoreRepository
import com.example.game.SnakeEngine
import com.example.game.SnakeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-port-xxhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Nokia Snake", appName)
    }

    @Test
    fun `high score repository persists score and mute flag offline`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HighScoreRepository(context)
        repo.saveHighScore(120)
        repo.saveHighScore(80) // Should not overwrite higher score
        assertEquals(120, repo.getHighScore())

        repo.setMuted(true)
        assertTrue(repo.isMuted())
    }

    @Test
    fun `welcome gameplay pause mute and game over screens render and respond`() {
        var uiState by mutableStateOf(SnakeEngine.createWelcomeState(highScore = 40, isMuted = false))
        var lastDirection: Direction? = null

        composeRule.setContent {
            NokiaSnakeApp(
                state = uiState,
                onPlayClick = {
                    uiState = SnakeEngine.createPlayingState(highScore = uiState.highScore, isMuted = uiState.isMuted)
                },
                onPlayAgainClick = {
                    uiState = SnakeEngine.createPlayingState(highScore = uiState.highScore, isMuted = uiState.isMuted)
                },
                onPauseResume = {
                    uiState = when (uiState.screenState) {
                        GameScreenState.PLAYING -> uiState.copy(screenState = GameScreenState.PAUSED)
                        GameScreenState.PAUSED -> uiState.copy(screenState = GameScreenState.PLAYING)
                        else -> uiState
                    }
                },
                onResumeClick = {
                    uiState = uiState.copy(screenState = GameScreenState.PLAYING)
                },
                onRestart = {
                    uiState = SnakeEngine.createPlayingState(highScore = uiState.highScore, isMuted = uiState.isMuted)
                },
                onMenuClick = {
                    uiState = SnakeEngine.createWelcomeState(highScore = uiState.highScore, isMuted = uiState.isMuted)
                },
                onToggleMute = {
                    uiState = uiState.copy(isMuted = !uiState.isMuted)
                },
                onDirectionInput = { dir ->
                    lastDirection = dir
                }
            )
        }

        // Welcome screen assertions
        composeRule.onNodeWithTag("welcome_brand_text").assertIsDisplayed()
        composeRule.onNodeWithText("SABU TALAVAR").assertIsDisplayed()
        composeRule.onNodeWithText("NOKIA SNAKE GAME").assertIsDisplayed()
        composeRule.onNodeWithTag("play_game_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Gameplay screen assertions
        composeRule.onNodeWithTag("gameplay_brand_text").assertIsDisplayed()
        composeRule.onNodeWithText("SCORE: 0").assertIsDisplayed()
        composeRule.onNodeWithText("HIGH SCORE: 40").assertIsDisplayed()
        composeRule.onNodeWithTag("snake_canvas").assertIsDisplayed()

        // Directional pad buttons
        composeRule.onNodeWithTag("dpad_up_button").assertIsDisplayed().performClick()
        assertEquals(Direction.UP, lastDirection)
        composeRule.onNodeWithTag("dpad_down_button").assertIsDisplayed().performClick()
        assertEquals(Direction.DOWN, lastDirection)
        composeRule.onNodeWithTag("dpad_left_button").assertIsDisplayed().performClick()
        assertEquals(Direction.LEFT, lastDirection)
        composeRule.onNodeWithTag("dpad_right_button").assertIsDisplayed().performClick()
        assertEquals(Direction.RIGHT, lastDirection)

        // Touchscreen swipe controls on LCD canvas
        composeRule.onNodeWithTag("snake_canvas").performTouchInput { swipeUp() }
        assertEquals(Direction.UP, lastDirection)
        composeRule.onNodeWithTag("snake_canvas").performTouchInput { swipeLeft() }
        assertEquals(Direction.LEFT, lastDirection)
        composeRule.onNodeWithTag("snake_canvas").performTouchInput { swipeDown() }
        assertEquals(Direction.DOWN, lastDirection)
        composeRule.onNodeWithTag("snake_canvas").performTouchInput { swipeRight() }
        assertEquals(Direction.RIGHT, lastDirection)

        // Mute button toggle
        composeRule.onNodeWithTag("mute_button").performClick()
        composeRule.waitForIdle()
        assertTrue(uiState.isMuted)

        // Pause and Resume
        composeRule.onNodeWithTag("pause_resume_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("paused_banner_text").assertIsDisplayed()
        composeRule.onNodeWithTag("resume_button").performClick()
        composeRule.waitForIdle()
        assertEquals(GameScreenState.PLAYING, uiState.screenState)

        // Game Over screen
        uiState = SnakeUiState(
            screenState = GameScreenState.GAME_OVER,
            score = 90,
            highScore = 90,
            isNewHighScore = true
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_over_title").assertIsDisplayed()
        composeRule.onNodeWithText("GAME OVER").assertIsDisplayed()
        composeRule.onNodeWithText("YOUR SCORE").assertIsDisplayed()
        composeRule.onNodeWithText("90").assertIsDisplayed()
        composeRule.onNodeWithTag("play_again_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(GameScreenState.PLAYING, uiState.screenState)
    }
}
