package com.example.game

import kotlin.random.Random

object SnakeEngine {
    const val GRID_SIZE = 20
    const val BASE_TICK_MS = 195L
    const val MIN_TICK_MS = 65L
    const val TICK_STEP_MS = 12L
    const val FOODS_PER_LEVEL = 3
    const val POINTS_PER_FOOD = 10
    const val BONUS_POINTS = 30
    const val BONUS_FOOD_INTERVAL = 5
    const val BONUS_DURATION_TICKS = 36

    fun createWelcomeState(
        highScore: Int,
        isMuted: Boolean
    ): SnakeUiState {
        val initialSnake = listOf(
            GridPoint(10, 10),
            GridPoint(9, 10),
            GridPoint(8, 10),
            GridPoint(7, 10)
        )
        return SnakeUiState(
            screenState = GameScreenState.WELCOME,
            gridWidth = GRID_SIZE,
            gridHeight = GRID_SIZE,
            snake = initialSnake,
            direction = Direction.RIGHT,
            food = GridPoint(15, 10),
            highScore = highScore,
            isMuted = isMuted
        )
    }

    fun createPlayingState(
        highScore: Int,
        isMuted: Boolean,
        random: Random = Random.Default
    ): SnakeUiState {
        val centerY = GRID_SIZE / 2
        val initialSnake = listOf(
            GridPoint(8, centerY),
            GridPoint(7, centerY),
            GridPoint(6, centerY),
            GridPoint(5, centerY)
        )
        val food = spawnFood(
            gridWidth = GRID_SIZE,
            gridHeight = GRID_SIZE,
            occupied = initialSnake.toSet(),
            random = random
        )
        return SnakeUiState(
            screenState = GameScreenState.PLAYING,
            gridWidth = GRID_SIZE,
            gridHeight = GRID_SIZE,
            snake = initialSnake,
            direction = Direction.RIGHT,
            food = food,
            bonusFood = null,
            bonusTicksRemaining = 0,
            score = 0,
            highScore = highScore,
            isNewHighScore = false,
            speedLevel = 1,
            tickDelayMs = BASE_TICK_MS,
            isMuted = isMuted,
            foodsEaten = 0
        )
    }

    fun canQueueDirection(
        currentDirection: Direction,
        queuedDirections: List<Direction>,
        requested: Direction
    ): Boolean {
        if (queuedDirections.size >= 2) return false
        val effectiveLast = queuedDirections.lastOrNull() ?: currentDirection
        return requested != effectiveLast && !requested.isOpposite(effectiveLast)
    }

    fun step(
        state: SnakeUiState,
        requestedDirection: Direction?,
        random: Random = Random.Default
    ): StepResult {
        if (state.screenState != GameScreenState.PLAYING || state.snake.isEmpty()) {
            return StepResult(state, StepEvent.MOVED)
        }

        val activeDirection = if (
            requestedDirection != null &&
            !requestedDirection.isOpposite(state.direction)
        ) {
            requestedDirection
        } else {
            state.direction
        }

        val head = state.snake.first()
        val nextHead = when (activeDirection) {
            Direction.UP -> GridPoint(head.x, head.y - 1)
            Direction.DOWN -> GridPoint(head.x, head.y + 1)
            Direction.LEFT -> GridPoint(head.x - 1, head.y)
            Direction.RIGHT -> GridPoint(head.x + 1, head.y)
        }

        // Wall collision check
        if (
            nextHead.x < 0 ||
            nextHead.x >= state.gridWidth ||
            nextHead.y < 0 ||
            nextHead.y >= state.gridHeight
        ) {
            return StepResult(
                state = state.copy(
                    screenState = GameScreenState.GAME_OVER,
                    direction = activeDirection
                ),
                event = StepEvent.GAME_OVER
            )
        }

        val ateRegularFood = nextHead == state.food
        val ateBonusFood = state.bonusFood != null && nextHead == state.bonusFood
        val willGrow = ateRegularFood || ateBonusFood

        val bodyToCheck = if (willGrow) state.snake else state.snake.dropLast(1)
        if (nextHead in bodyToCheck) {
            return StepResult(
                state = state.copy(
                    screenState = GameScreenState.GAME_OVER,
                    direction = activeDirection
                ),
                event = StepEvent.GAME_OVER
            )
        }

        val newSnake = buildList {
            add(nextHead)
            addAll(if (willGrow) state.snake else state.snake.dropLast(1))
        }

        var newScore = state.score
        var newFoodsEaten = state.foodsEaten
        var newFood = state.food
        var newBonusFood = state.bonusFood
        var newBonusTicks = if (state.bonusFood != null) state.bonusTicksRemaining - 1 else 0
        if (newBonusTicks <= 0) {
            newBonusFood = null
            newBonusTicks = 0
        }

        val event = when {
            ateRegularFood -> {
                newScore += POINTS_PER_FOOD
                newFoodsEaten += 1
                val occupied = buildSet {
                    addAll(newSnake)
                    if (newBonusFood != null) add(newBonusFood)
                }
                newFood = spawnFood(state.gridWidth, state.gridHeight, occupied, random)

                if (newFoodsEaten % BONUS_FOOD_INTERVAL == 0 && newBonusFood == null) {
                    val bonusOccupied = occupied + newFood
                    val spawnedBonus = spawnFood(state.gridWidth, state.gridHeight, bonusOccupied, random)
                    if (spawnedBonus !in bonusOccupied) {
                        newBonusFood = spawnedBonus
                        newBonusTicks = BONUS_DURATION_TICKS
                    }
                }
                StepEvent.ATE_FOOD
            }
            ateBonusFood -> {
                newScore += BONUS_POINTS
                newBonusFood = null
                newBonusTicks = 0
                StepEvent.ATE_BONUS
            }
            else -> StepEvent.MOVED
        }

        val speedLevel = 1 + (newFoodsEaten / FOODS_PER_LEVEL)
        val tickDelay = (BASE_TICK_MS - (speedLevel - 1) * TICK_STEP_MS).coerceAtLeast(MIN_TICK_MS)
        val updatedHighScore = maxOf(state.highScore, newScore)
        val isNewRecord = state.isNewHighScore || (newScore > state.highScore && newScore > 0)

        return StepResult(
            state = state.copy(
                snake = newSnake,
                direction = activeDirection,
                food = newFood,
                bonusFood = newBonusFood,
                bonusTicksRemaining = newBonusTicks,
                score = newScore,
                highScore = updatedHighScore,
                isNewHighScore = isNewRecord,
                speedLevel = speedLevel,
                tickDelayMs = tickDelay,
                foodsEaten = newFoodsEaten
            ),
            event = event
        )
    }

    fun spawnFood(
        gridWidth: Int,
        gridHeight: Int,
        occupied: Set<GridPoint>,
        random: Random = Random.Default
    ): GridPoint {
        val available = ArrayList<GridPoint>(gridWidth * gridHeight)
        for (y in 0 until gridHeight) {
            for (x in 0 until gridWidth) {
                val pt = GridPoint(x, y)
                if (pt !in occupied) {
                    available.add(pt)
                }
            }
        }
        return if (available.isNotEmpty()) {
            available[random.nextInt(available.size)]
        } else {
            GridPoint(0, 0)
        }
    }
}
