package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import com.example.game.Direction
import com.example.game.GameScreenState
import com.example.game.SnakeUiState
import com.example.game.SnakeViewModel
import com.example.ui.components.NokiaPhoneShell
import com.example.ui.theme.NokiaSnakeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SnakeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        configureImmersivePortraitBars()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseGame()
            }

            NokiaSnakeApp(
                state = uiState,
                onPlayClick = viewModel::startGame,
                onPlayAgainClick = viewModel::restartGame,
                onPauseResume = viewModel::togglePause,
                onResumeClick = viewModel::resumeGame,
                onRestart = viewModel::restartGame,
                onMenuClick = viewModel::returnToMenu,
                onToggleMute = viewModel::toggleMute,
                onDirectionInput = viewModel::onDirectionInput
            )
        }
    }

    private fun configureImmersivePortraitBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
fun NokiaSnakeApp(
    state: SnakeUiState,
    onPlayClick: () -> Unit,
    onPlayAgainClick: () -> Unit,
    onPauseResume: () -> Unit,
    onResumeClick: () -> Unit,
    onRestart: () -> Unit,
    onMenuClick: () -> Unit,
    onToggleMute: () -> Unit,
    onDirectionInput: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.screenState != GameScreenState.WELCOME) {
        when (state.screenState) {
            GameScreenState.PLAYING -> onPauseResume()
            GameScreenState.PAUSED, GameScreenState.GAME_OVER -> onMenuClick()
            GameScreenState.WELCOME -> Unit
        }
    }

    NokiaSnakeTheme {
        NokiaPhoneShell(
            state = state,
            onPlayClick = onPlayClick,
            onPlayAgainClick = onPlayAgainClick,
            onPauseResume = onPauseResume,
            onResumeClick = onResumeClick,
            onRestart = onRestart,
            onMenuClick = onMenuClick,
            onToggleMute = onToggleMute,
            onDirectionInput = onDirectionInput,
            modifier = modifier
                .fillMaxSize()
                .focusable()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (keyEvent.key) {
                        Key.DirectionUp, Key.W -> {
                            onDirectionInput(Direction.UP)
                            true
                        }
                        Key.DirectionDown, Key.S -> {
                            onDirectionInput(Direction.DOWN)
                            true
                        }
                        Key.DirectionLeft, Key.A -> {
                            onDirectionInput(Direction.LEFT)
                            true
                        }
                        Key.DirectionRight, Key.D -> {
                            onDirectionInput(Direction.RIGHT)
                            true
                        }
                        Key.Spacebar, Key.P -> {
                            onPauseResume()
                            true
                        }
                        else -> false
                    }
                }
        )
    }
}
