package com.example.game

enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT;

    fun isOpposite(other: Direction): Boolean = when (this) {
        UP -> other == DOWN
        DOWN -> other == UP
        LEFT -> other == RIGHT
        RIGHT -> other == LEFT
    }
}

enum class GameScreenState {
    WELCOME,
    PLAYING,
    PAUSED,
    GAME_OVER
}

enum class StepEvent {
    MOVED,
    ATE_FOOD,
    ATE_BONUS,
    GAME_OVER
}

data class GridPoint(
    val x: Int,
    val y: Int
)

data class SnakeUiState(
    val screenState: GameScreenState = GameScreenState.WELCOME,
    val gridWidth: Int = SnakeEngine.GRID_SIZE,
    val gridHeight: Int = SnakeEngine.GRID_SIZE,
    val snake: List<GridPoint> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val food: GridPoint = GridPoint(14, 10),
    val bonusFood: GridPoint? = null,
    val bonusTicksRemaining: Int = 0,
    val score: Int = 0,
    val highScore: Int = 0,
    val isNewHighScore: Boolean = false,
    val speedLevel: Int = 1,
    val tickDelayMs: Long = SnakeEngine.BASE_TICK_MS,
    val isMuted: Boolean = false,
    val foodsEaten: Int = 0
)

data class StepResult(
    val state: SnakeUiState,
    val event: StepEvent
)
