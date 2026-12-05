package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SnakeViewModel(
    application: Application,
    private val repository: HighScoreRepository,
    private val soundEffects: SoundEffects
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = HighScoreRepository(application),
        soundEffects = RetroSoundPlayer()
    )

    private val _uiState = MutableStateFlow(
        SnakeEngine.createWelcomeState(
            highScore = repository.getHighScore(),
            isMuted = repository.isMuted()
        )
    )
    val uiState: StateFlow<SnakeUiState> = _uiState.asStateFlow()

    private val directionQueue = ArrayDeque<Direction>()
    private var loopJob: Job? = null

    fun startGame() {
        directionQueue.clear()
        val current = _uiState.value
        val playing = SnakeEngine.createPlayingState(
            highScore = maxOf(current.highScore, repository.getHighScore()),
            isMuted = current.isMuted
        )
        _uiState.value = playing
        if (!playing.isMuted) {
            soundEffects.playStart()
        }
        startGameLoop()
    }

    fun restartGame() {
        startGame()
    }

    fun returnToMenu() {
        loopJob?.cancel()
        directionQueue.clear()
        val current = _uiState.value
        _uiState.value = SnakeEngine.createWelcomeState(
            highScore = maxOf(current.highScore, repository.getHighScore()),
            isMuted = current.isMuted
        )
        if (!current.isMuted) {
            soundEffects.playClick()
        }
    }

    fun togglePause() {
        when (_uiState.value.screenState) {
            GameScreenState.PLAYING -> pauseGame()
            GameScreenState.PAUSED -> resumeGame()
            else -> Unit
        }
    }

    fun pauseGame() {
        if (_uiState.value.screenState != GameScreenState.PLAYING) return
        loopJob?.cancel()
        _uiState.update { it.copy(screenState = GameScreenState.PAUSED) }
        if (!_uiState.value.isMuted) {
            soundEffects.playClick()
        }
    }

    fun resumeGame() {
        if (_uiState.value.screenState != GameScreenState.PAUSED) return
        _uiState.update { it.copy(screenState = GameScreenState.PLAYING) }
        if (!_uiState.value.isMuted) {
            soundEffects.playClick()
        }
        startGameLoop()
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        repository.setMuted(nextMuted)
        _uiState.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            soundEffects.playClick()
        }
    }

    fun onDirectionInput(requested: Direction) {
        val current = _uiState.value
        if (current.screenState != GameScreenState.PLAYING) return

        val queuedList = directionQueue.toList()
        if (SnakeEngine.canQueueDirection(current.direction, queuedList, requested)) {
            directionQueue.addLast(requested)
        }
    }

    private fun startGameLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (true) {
                val delayMs = _uiState.value.tickDelayMs
                delay(delayMs)
                if (_uiState.value.screenState != GameScreenState.PLAYING) break

                val nextDir = if (directionQueue.isNotEmpty()) directionQueue.removeFirst() else null
                val result = SnakeEngine.step(_uiState.value, nextDir)
                _uiState.value = result.state

                when (result.event) {
                    StepEvent.ATE_FOOD -> {
                        repository.saveHighScore(result.state.highScore)
                        if (!result.state.isMuted) soundEffects.playEat()
                    }
                    StepEvent.ATE_BONUS -> {
                        repository.saveHighScore(result.state.highScore)
                        if (!result.state.isMuted) soundEffects.playBonus()
                    }
                    StepEvent.GAME_OVER -> {
                        repository.saveHighScore(result.state.highScore)
                        if (!result.state.isMuted) soundEffects.playGameOver()
                        break
                    }
                    StepEvent.MOVED -> Unit
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
        soundEffects.release()
    }
}
