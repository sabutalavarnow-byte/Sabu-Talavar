package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeEngineTest {

    @Test
    fun `snake moves in active direction`() {
        val initial = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            gridWidth = 20,
            gridHeight = 20,
            snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(15, 15)
        )

        val result = SnakeEngine.step(initial, null, Random(42))
        assertEquals(StepEvent.MOVED, result.event)
        assertEquals(GridPoint(6, 5), result.state.snake.first())
        assertEquals(3, result.state.snake.size)
    }

    @Test
    fun `snake cannot reverse directly into itself`() {
        assertFalse(SnakeEngine.canQueueDirection(Direction.RIGHT, emptyList(), Direction.LEFT))
        assertFalse(SnakeEngine.canQueueDirection(Direction.UP, emptyList(), Direction.DOWN))
        assertTrue(SnakeEngine.canQueueDirection(Direction.RIGHT, emptyList(), Direction.UP))

        // Rapid double-turn queue: RIGHT -> UP -> LEFT is legal and prevents 180 reversal
        assertTrue(SnakeEngine.canQueueDirection(Direction.RIGHT, listOf(Direction.UP), Direction.LEFT))
        // Cannot queue more than 2 turns
        assertFalse(
            SnakeEngine.canQueueDirection(
                Direction.RIGHT,
                listOf(Direction.UP, Direction.LEFT),
                Direction.DOWN
            )
        )

        val state = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(15, 15)
        )
        val result = SnakeEngine.step(state, Direction.LEFT, Random(42))
        assertEquals(Direction.RIGHT, result.state.direction)
        assertEquals(GridPoint(6, 5), result.state.snake.first())
    }

    @Test
    fun `snake grows and score increases when eating food`() {
        val state = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(6, 5),
            score = 0,
            highScore = 0
        )

        val result = SnakeEngine.step(state, null, Random(1))
        assertEquals(StepEvent.ATE_FOOD, result.event)
        assertEquals(4, result.state.snake.size)
        assertEquals(SnakeEngine.POINTS_PER_FOOD, result.state.score)
        assertEquals(SnakeEngine.POINTS_PER_FOOD, result.state.highScore)
        assertTrue(result.state.isNewHighScore)
    }

    @Test
    fun `difficulty increases and tick delay decreases as foods are eaten`() {
        var state = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(6, 5),
            foodsEaten = 2,
            speedLevel = 1,
            tickDelayMs = SnakeEngine.BASE_TICK_MS
        )

        val result = SnakeEngine.step(state, null, Random(1))
        state = result.state
        assertEquals(3, state.foodsEaten)
        assertEquals(2, state.speedLevel)
        assertTrue(state.tickDelayMs < SnakeEngine.BASE_TICK_MS)
    }

    @Test
    fun `wall collision triggers game over`() {
        val state = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            gridWidth = 20,
            gridHeight = 20,
            snake = listOf(GridPoint(19, 5), GridPoint(18, 5), GridPoint(17, 5)),
            direction = Direction.RIGHT,
            food = GridPoint(2, 2)
        )

        val result = SnakeEngine.step(state, null, Random(1))
        assertEquals(StepEvent.GAME_OVER, result.event)
        assertEquals(GameScreenState.GAME_OVER, result.state.screenState)
    }

    @Test
    fun `self collision triggers game over`() {
        val state = SnakeUiState(
            screenState = GameScreenState.PLAYING,
            gridWidth = 20,
            gridHeight = 20,
            snake = listOf(
                GridPoint(5, 5),
                GridPoint(5, 6),
                GridPoint(6, 6),
                GridPoint(6, 5),
                GridPoint(6, 4)
            ),
            direction = Direction.UP,
            food = GridPoint(0, 0)
        )

        // Turning RIGHT moves head from (5,5) into (6,5) which is occupied by body
        val result = SnakeEngine.step(state, Direction.RIGHT, Random(1))
        assertEquals(StepEvent.GAME_OVER, result.event)
        assertEquals(GameScreenState.GAME_OVER, result.state.screenState)
    }
}
