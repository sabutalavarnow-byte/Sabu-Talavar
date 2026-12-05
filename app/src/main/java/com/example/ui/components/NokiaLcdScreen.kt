package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.GameScreenState
import com.example.game.SnakeUiState
import com.example.ui.theme.LcdBackground
import com.example.ui.theme.LcdBackgroundLit
import com.example.ui.theme.LcdBorderShadow
import com.example.ui.theme.LcdInk
import com.example.ui.theme.LcdInkDark
import com.example.ui.theme.LcdPixelOff

@Composable
fun NokiaLcdScreen(
    state: SnakeUiState,
    onPlayClick: () -> Unit,
    onPlayAgainClick: () -> Unit,
    onResumeClick: () -> Unit,
    onRestartClick: () -> Unit,
    onMenuClick: () -> Unit,
    onSwipeDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(LcdBackgroundLit, LcdBackground)
                )
            )
            .border(3.dp, LcdBorderShadow, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        val compactLcd = maxHeight < 240.dp

        when (state.screenState) {
            GameScreenState.WELCOME -> WelcomeLcdContent(
                highScore = state.highScore,
                compact = compactLcd,
                onPlayClick = onPlayClick
            )
            GameScreenState.PLAYING, GameScreenState.PAUSED -> GameplayLcdContent(
                state = state,
                compact = compactLcd,
                onResumeClick = onResumeClick,
                onRestartClick = onRestartClick,
                onSwipeDirection = onSwipeDirection
            )
            GameScreenState.GAME_OVER -> GameOverLcdContent(
                state = state,
                compact = compactLcd,
                onPlayAgainClick = onPlayAgainClick,
                onMenuClick = onMenuClick
            )
        }
    }
}

@Composable
private fun WelcomeLcdContent(
    highScore: Int,
    compact: Boolean,
    onPlayClick: () -> Unit
) {
    val grayscaleMatrix = ColorMatrix().apply { setToSaturation(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Brand Strip
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.brand_name),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = if (compact) 13.sp else 16.sp,
                    lineHeight = if (compact) 16.sp else 22.sp
                ),
                color = LcdInkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("welcome_brand_text")
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(2.dp)
                    .background(LcdInk)
            )
        }

        // Personalized Retro LCD Portrait + Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 44.dp else 72.dp)
                    .border(2.dp, LcdInkDark, RoundedCornerShape(4.dp))
                    .background(LcdPixelOff)
                    .padding(2.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sabu_avatar),
                    contentDescription = stringResource(R.string.avatar_content_desc),
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(grayscaleMatrix),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(LcdBackground.copy(alpha = 0.32f))
                )
            }

            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (compact) 11.sp else 14.sp,
                    lineHeight = if (compact) 14.sp else 20.sp
                ),
                color = LcdInkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("welcome_game_title")
            )

            Text(
                text = stringResource(R.string.high_score_label, highScore),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = if (compact) 8.sp else 10.sp
                ),
                color = LcdInk,
                textAlign = TextAlign.Center
            )
        }

        // Play Action Button inside LCD
        Button(
            onClick = onPlayClick,
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LcdInkDark,
                contentColor = LcdBackgroundLit
            ),
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(48.dp)
                .testTag("play_game_button")
        ) {
            Text(
                text = stringResource(R.string.play_game),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = if (compact) 10.sp else 12.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GameplayLcdContent(
    state: SnakeUiState,
    compact: Boolean,
    onResumeClick: () -> Unit,
    onRestartClick: () -> Unit,
    onSwipeDirection: (Direction) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand & Score HUD Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.brand_name),
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdInkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("gameplay_brand_text")
                )
                Text(
                    text = stringResource(R.string.level_label, state.speedLevel),
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdInk,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LcdPixelOff.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
                    .border(1.dp, LcdInk, RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.score_label, state.score),
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdInkDark,
                    modifier = Modifier.testTag("score_text")
                )
                Text(
                    text = stringResource(R.string.high_score_label, state.highScore),
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdInkDark,
                    modifier = Modifier.testTag("high_score_text")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Square Game Arena
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .fillMaxSize()
                ) {
                    SnakeLcdCanvas(
                        state = state,
                        onSwipeDirection = onSwipeDirection
                    )
                }
            }
        }

        if (state.screenState == GameScreenState.PAUSED) {
            PausedLcdOverlay(
                compact = compact,
                onResumeClick = onResumeClick,
                onRestartClick = onRestartClick
            )
        }
    }
}

@Composable
private fun PausedLcdOverlay(
    compact: Boolean,
    onResumeClick: () -> Unit,
    onRestartClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LcdBackground.copy(alpha = 0.90f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {}
        )
        Column(
            modifier = Modifier
                .border(2.dp, LcdInkDark, RoundedCornerShape(4.dp))
                .background(LcdBackgroundLit)
                .verticalScroll(rememberScrollState())
                .padding(if (compact) 8.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            Text(
                text = stringResource(R.string.paused_banner),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (compact) 12.sp else 15.sp
                ),
                color = LcdInkDark,
                modifier = Modifier.testTag("paused_banner_text")
            )

            Button(
                onClick = onResumeClick,
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LcdInkDark,
                    contentColor = LcdBackgroundLit
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("resume_button")
            ) {
                Text(
                    text = stringResource(R.string.resume_label),
                    style = MaterialTheme.typography.titleSmall
                )
            }

            OutlinedButton(
                onClick = onRestartClick,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(2.dp, LcdInkDark),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = LcdInkDark
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("overlay_restart_button")
            ) {
                Text(
                    text = stringResource(R.string.restart_label),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun GameOverLcdContent(
    state: SnakeUiState,
    compact: Boolean,
    onPlayAgainClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.brand_name),
            style = MaterialTheme.typography.labelSmall,
            color = LcdInk
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
        ) {
            Text(
                text = stringResource(R.string.game_over_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = if (compact) 14.sp else 18.sp
                ),
                color = LcdInkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("game_over_title")
            )

            if (state.isNewHighScore) {
                Box(
                    modifier = Modifier
                        .background(LcdInkDark, RoundedCornerShape(3.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.new_record_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = LcdBackgroundLit
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .border(2.dp, LcdInkDark, RoundedCornerShape(4.dp))
                    .background(LcdPixelOff.copy(alpha = 0.6f))
                    .padding(vertical = if (compact) 6.dp else 10.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.your_score_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = LcdInk,
                    modifier = Modifier.testTag("your_score_label")
                )
                Text(
                    text = state.score.toString(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = if (compact) 18.sp else 24.sp
                    ),
                    color = LcdInkDark,
                    modifier = Modifier.testTag("final_score_value")
                )
                Text(
                    text = stringResource(R.string.high_score_label, state.highScore),
                    style = MaterialTheme.typography.labelSmall,
                    color = LcdInk
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPlayAgainClick,
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LcdInkDark,
                    contentColor = LcdBackgroundLit
                ),
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("play_again_button")
            ) {
                Text(
                    text = stringResource(R.string.play_again),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = onMenuClick,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(2.dp, LcdInkDark),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LcdInkDark),
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("menu_button")
            ) {
                Text(
                    text = stringResource(R.string.main_menu),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }
    }
}
