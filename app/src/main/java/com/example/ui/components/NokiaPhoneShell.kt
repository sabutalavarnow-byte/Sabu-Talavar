package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.SnakeUiState
import com.example.ui.theme.NokiaBezelBlack
import com.example.ui.theme.NokiaChassisDark
import com.example.ui.theme.NokiaChassisEdge
import com.example.ui.theme.NokiaChassisMid
import com.example.ui.theme.NokiaFaceplateHighlight
import com.example.ui.theme.NokiaFaceplateShadow
import com.example.ui.theme.NokiaFaceplateSilver
import com.example.ui.theme.NokiaKeyShadow
import com.example.ui.theme.NokiaSpeakerSlot

@Composable
fun NokiaPhoneShell(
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(NokiaChassisDark, NokiaChassisMid, NokiaChassisDark)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val isCompactHeight = maxHeight < 620.dp
            val shellPaddingV = if (isCompactHeight) 8.dp else 12.dp
            val shellPaddingH = if (isCompactHeight) 10.dp else 14.dp
            val sectionGap = if (isCompactHeight) 6.dp else 10.dp

            // Classic Nokia 3310 Handheld Body
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(if (isCompactHeight) 24.dp else 34.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(NokiaChassisMid, NokiaChassisDark)
                        )
                    )
                    .border(
                        width = 3.dp,
                        color = NokiaChassisEdge,
                        shape = RoundedCornerShape(if (isCompactHeight) 24.dp else 34.dp)
                    )
                    .padding(horizontal = shellPaddingH, vertical = shellPaddingV),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Speaker Grille & Nokia Branding
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 3.dp else 6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) {
                            Box(
                                modifier = Modifier
                                    .size(width = 10.dp, height = 4.dp)
                                    .background(NokiaSpeakerSlot, CircleShape)
                                    .border(0.5.dp, NokiaChassisEdge, CircleShape)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.device_badge),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (isCompactHeight) 9.sp else 11.sp,
                            letterSpacing = 2.sp
                        ),
                        color = NokiaFaceplateHighlight
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 6.dp))

                // Metallic Silver Faceplate Framing the Recessed Green LCD
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (isCompactHeight) 14.dp else 20.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    NokiaFaceplateHighlight,
                                    NokiaFaceplateSilver,
                                    NokiaFaceplateShadow
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            color = NokiaKeyShadow,
                            shape = RoundedCornerShape(if (isCompactHeight) 14.dp else 20.dp)
                        )
                        .padding(if (isCompactHeight) 6.dp else 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(if (isCompactHeight) 8.dp else 12.dp))
                            .background(NokiaBezelBlack)
                            .padding(if (isCompactHeight) 4.dp else 6.dp)
                    ) {
                        NokiaLcdScreen(
                            state = state,
                            onPlayClick = onPlayClick,
                            onPlayAgainClick = onPlayAgainClick,
                            onResumeClick = onResumeClick,
                            onRestartClick = onRestart,
                            onMenuClick = onMenuClick,
                            onSwipeDirection = onDirectionInput,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(sectionGap))

                // Tactile Function Bar (Pause/Resume, Restart, Mute)
                NokiaFunctionBar(
                    screenState = state.screenState,
                    isMuted = state.isMuted,
                    onPauseResume = onPauseResume,
                    onRestart = onRestart,
                    onToggleMute = onToggleMute
                )

                Spacer(modifier = Modifier.height(sectionGap))

                // Four Large Directional Buttons (UP, DOWN, LEFT, RIGHT)
                NokiaDirectionalPad(
                    onDirectionClick = onDirectionInput,
                    compact = isCompactHeight
                )

                if (!isCompactHeight) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.swipe_hint),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                        color = NokiaFaceplateSilver.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
