package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.game.Direction
import com.example.game.GridPoint
import com.example.game.SnakeUiState
import com.example.ui.theme.LcdInk
import com.example.ui.theme.LcdInkDark
import com.example.ui.theme.LcdPixelOff
import kotlin.math.abs

@Composable
fun SnakeLcdCanvas(
    state: SnakeUiState,
    onSwipeDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    val swipeThresholdPx = with(LocalDensity.current) { 24.dp.toPx() }
    val pulseTransition = rememberInfiniteTransition(label = "food_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("snake_canvas")
            .semantics {
                contentDescription = "Nokia Snake LCD game board, score ${state.score}"
            }
            .pointerInput(Unit) {
                var accumulatedX = 0f
                var accumulatedY = 0f
                var dispatchedInGesture = false

                detectDragGestures(
                    onDragStart = {
                        accumulatedX = 0f
                        accumulatedY = 0f
                        dispatchedInGesture = false
                    },
                    onDragEnd = {
                        accumulatedX = 0f
                        accumulatedY = 0f
                        dispatchedInGesture = false
                    },
                    onDragCancel = {
                        accumulatedX = 0f
                        accumulatedY = 0f
                        dispatchedInGesture = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedX += dragAmount.x
                        accumulatedY += dragAmount.y

                        if (!dispatchedInGesture) {
                            val absX = abs(accumulatedX)
                            val absY = abs(accumulatedY)
                            if (absX >= swipeThresholdPx || absY >= swipeThresholdPx) {
                                val direction = if (absX > absY) {
                                    if (accumulatedX > 0f) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (accumulatedY > 0f) Direction.DOWN else Direction.UP
                                }
                                onSwipeDirection(direction)
                                dispatchedInGesture = true
                                accumulatedX = 0f
                                accumulatedY = 0f
                            }
                        } else {
                            // Allow chained swipes in a single continuous drag
                            val absX = abs(accumulatedX)
                            val absY = abs(accumulatedY)
                            if (absX >= swipeThresholdPx * 1.4f || absY >= swipeThresholdPx * 1.4f) {
                                val direction = if (absX > absY) {
                                    if (accumulatedX > 0f) Direction.RIGHT else Direction.LEFT
                                } else {
                                    if (accumulatedY > 0f) Direction.DOWN else Direction.UP
                                }
                                onSwipeDirection(direction)
                                accumulatedX = 0f
                                accumulatedY = 0f
                            }
                        }
                    }
                )
            }
    ) {
        val cols = state.gridWidth.coerceAtLeast(1)
        val rows = state.gridHeight.coerceAtLeast(1)
        val boardPx = minOf(size.width, size.height)
        val originX = (size.width - boardPx) / 2f
        val originY = (size.height - boardPx) / 2f
        val cellSize = boardPx / cols
        val gap = (cellSize * 0.12f).coerceAtLeast(1f)

        // Outer retro LCD pixel border
        drawRect(
            color = LcdInk,
            topLeft = Offset(originX, originY),
            size = Size(boardPx, boardPx),
            style = Stroke(width = (cellSize * 0.18f).coerceAtLeast(2f))
        )

        // Subtle LCD matrix unlit pixels
        val inset = cellSize * 0.18f
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                drawRect(
                    color = LcdPixelOff.copy(alpha = 0.55f),
                    topLeft = Offset(
                        x = originX + x * cellSize + inset,
                        y = originY + y * cellSize + inset
                    ),
                    size = Size(cellSize - inset * 2f, cellSize - inset * 2f)
                )
            }
        }

        // Regular food (classic Nokia 4-pixel diamond / cross food)
        drawNokiaFood(
            originX = originX,
            originY = originY,
            cellSize = cellSize,
            point = state.food,
            alpha = pulseAlpha
        )

        // Bonus food (classic Nokia blinking critter)
        state.bonusFood?.let { bonus ->
            drawNokiaBonusFood(
                originX = originX,
                originY = originY,
                cellSize = cellSize,
                point = bonus,
                alpha = pulseAlpha
            )
        }

        // Snake segments
        state.snake.forEachIndexed { index, segment ->
            val segX = originX + segment.x * cellSize
            val segY = originY + segment.y * cellSize
            if (index == 0) {
                drawSnakeHead(
                    x = segX,
                    y = segY,
                    cellSize = cellSize,
                    direction = state.direction
                )
            } else {
                val isTail = index == state.snake.lastIndex
                val pad = if (isTail) gap * 1.4f else gap * 0.7f
                drawRect(
                    color = LcdInk,
                    topLeft = Offset(segX + pad, segY + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f)
                )
                // Inner retro pixel texture on alternating body blocks
                if (!isTail && index % 2 == 1) {
                    val innerPad = cellSize * 0.34f
                    drawRect(
                        color = LcdPixelOff,
                        topLeft = Offset(segX + innerPad, segY + innerPad),
                        size = Size(cellSize - innerPad * 2f, cellSize - innerPad * 2f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawSnakeHead(
    x: Float,
    y: Float,
    cellSize: Float,
    direction: Direction
) {
    val pad = (cellSize * 0.04f).coerceAtLeast(0.5f)
    drawRect(
        color = LcdInkDark,
        topLeft = Offset(x + pad, y + pad),
        size = Size(cellSize - pad * 2f, cellSize - pad * 2f)
    )

    val eyeSize = (cellSize * 0.2f).coerceAtLeast(2f)
    val near = cellSize * 0.2f
    val far = cellSize * 0.62f

    val (eye1, eye2) = when (direction) {
        Direction.RIGHT -> Offset(x + far, y + near) to Offset(x + far, y + far)
        Direction.LEFT -> Offset(x + near, y + near) to Offset(x + near, y + far)
        Direction.UP -> Offset(x + near, y + near) to Offset(x + far, y + near)
        Direction.DOWN -> Offset(x + near, y + far) to Offset(x + far, y + far)
    }

    drawRect(color = LcdPixelOff, topLeft = eye1, size = Size(eyeSize, eyeSize))
    drawRect(color = LcdPixelOff, topLeft = eye2, size = Size(eyeSize, eyeSize))
}

private fun DrawScope.drawNokiaFood(
    originX: Float,
    originY: Float,
    cellSize: Float,
    point: GridPoint,
    alpha: Float
) {
    val cx = originX + point.x * cellSize
    val cy = originY + point.y * cellSize
    val dot = cellSize / 3f
    val color = LcdInkDark.copy(alpha = alpha)

    // Classic 4-dot Nokia cross pellet
    drawRect(color = color, topLeft = Offset(cx + dot, cy), size = Size(dot, dot))
    drawRect(color = color, topLeft = Offset(cx, cy + dot), size = Size(dot, dot))
    drawRect(color = color, topLeft = Offset(cx + dot * 2f, cy + dot), size = Size(dot, dot))
    drawRect(color = color, topLeft = Offset(cx + dot, cy + dot * 2f), size = Size(dot, dot))
}

private fun DrawScope.drawNokiaBonusFood(
    originX: Float,
    originY: Float,
    cellSize: Float,
    point: GridPoint,
    alpha: Float
) {
    val cx = originX + point.x * cellSize
    val cy = originY + point.y * cellSize
    val pad = cellSize * 0.1f
    val color = LcdInkDark.copy(alpha = alpha)

    drawRect(
        color = color,
        topLeft = Offset(cx + pad, cy + pad),
        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
        style = Stroke(width = (cellSize * 0.18f).coerceAtLeast(2f))
    )
    val core = cellSize * 0.34f
    drawRect(
        color = color,
        topLeft = Offset(cx + (cellSize - core) / 2f, cy + (cellSize - core) / 2f),
        size = Size(core, core)
    )
}
