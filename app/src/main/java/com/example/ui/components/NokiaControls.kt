package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.GameScreenState
import com.example.ui.theme.NokiaChassisDark
import com.example.ui.theme.NokiaFaceplateShadow
import com.example.ui.theme.NokiaGreenAccent
import com.example.ui.theme.NokiaKeyHighlight
import com.example.ui.theme.NokiaKeyShadow
import com.example.ui.theme.NokiaKeySurface
import com.example.ui.theme.NokiaKeyText
import com.example.ui.theme.NokiaNaviKeyBlue
import com.example.ui.theme.NokiaNaviKeyBlueLight
import com.example.ui.theme.NokiaRedAccent

@Composable
fun NokiaFunctionBar(
    screenState: GameScreenState,
    isMuted: Boolean,
    onPauseResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlayingOrPaused = screenState == GameScreenState.PLAYING || screenState == GameScreenState.PAUSED
    val isPaused = screenState == GameScreenState.PAUSED

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Soft Key: Pause / Resume
        NokiaSoftKeyButton(
            label = stringResource(if (isPaused) R.string.resume_label else R.string.pause_label),
            icon = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescriptionText = stringResource(R.string.cd_pause_toggle),
            enabled = isPlayingOrPaused,
            accentColor = if (isPaused) NokiaGreenAccent else NokiaKeySurface,
            onClick = onPauseResume,
            modifier = Modifier
                .weight(1f)
                .testTag("pause_resume_button")
        )

        // Center Navi Key: Restart
        NokiaSoftKeyButton(
            label = stringResource(R.string.restart_label),
            icon = Icons.Filled.Refresh,
            contentDescriptionText = stringResource(R.string.cd_restart),
            enabled = screenState != GameScreenState.WELCOME,
            accentColor = NokiaNaviKeyBlue,
            onClick = onRestart,
            modifier = Modifier
                .weight(1f)
                .testTag("restart_button")
        )

        // Right Soft Key: Mute / Sound Toggle
        NokiaSoftKeyButton(
            label = stringResource(if (isMuted) R.string.sound_off else R.string.sound_on),
            icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescriptionText = stringResource(R.string.cd_sound_toggle),
            enabled = true,
            accentColor = if (isMuted) NokiaRedAccent else NokiaKeySurface,
            onClick = onToggleMute,
            modifier = Modifier
                .weight(1f)
                .testTag("mute_button")
        )
    }
}

@Composable
private fun NokiaSoftKeyButton(
    label: String,
    icon: ImageVector,
    contentDescriptionText: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        border = BorderStroke(1.5.dp, if (enabled) NokiaKeyHighlight else NokiaKeyShadow),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = NokiaKeyText,
            disabledContainerColor = NokiaChassisDark,
            disabledContentColor = NokiaFaceplateShadow
        ),
        modifier = modifier
            .height(48.dp)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
            maxLines = 1
        )
    }
}

@Composable
fun NokiaDirectionalPad(
    onDirectionClick: (Direction) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val verticalGap = if (compact) 4.dp else 8.dp
    val upDownHeight = if (compact) 48.dp else 58.dp
    val leftRightHeight = if (compact) 48.dp else 62.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(verticalGap)
    ) {
        // UP Button
        DirectionalKeyButton(
            label = stringResource(R.string.dir_up),
            icon = Icons.Filled.KeyboardArrowUp,
            contentDescriptionText = stringResource(R.string.cd_dpad_up),
            compact = compact,
            onClick = { onDirectionClick(Direction.UP) },
            modifier = Modifier
                .width(108.dp)
                .height(upDownHeight)
                .testTag("dpad_up_button")
        )

        // LEFT - CENTER DOT - RIGHT Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DirectionalKeyButton(
                label = stringResource(R.string.dir_left),
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescriptionText = stringResource(R.string.cd_dpad_left),
                compact = compact,
                onClick = { onDirectionClick(Direction.LEFT) },
                modifier = Modifier
                    .width(98.dp)
                    .height(leftRightHeight)
                    .testTag("dpad_left_button")
            )

            // Decorative tactile Nokia 3310 center D-pad hub
            Box(
                modifier = Modifier
                    .size(if (compact) 28.dp else 36.dp)
                    .background(NokiaChassisDark, CircleShape)
                    .border(2.dp, NokiaNaviKeyBlueLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 10.dp else 12.dp)
                        .background(NokiaNaviKeyBlue, CircleShape)
                )
            }

            DirectionalKeyButton(
                label = stringResource(R.string.dir_right),
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescriptionText = stringResource(R.string.cd_dpad_right),
                compact = compact,
                onClick = { onDirectionClick(Direction.RIGHT) },
                modifier = Modifier
                    .width(98.dp)
                    .height(leftRightHeight)
                    .testTag("dpad_right_button")
            )
        }

        // DOWN Button
        DirectionalKeyButton(
            label = stringResource(R.string.dir_down),
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescriptionText = stringResource(R.string.cd_dpad_down),
            compact = compact,
            onClick = { onDirectionClick(Direction.DOWN) },
            modifier = Modifier
                .width(108.dp)
                .height(upDownHeight)
                .testTag("dpad_down_button")
        )
    }
}

@Composable
private fun DirectionalKeyButton(
    label: String,
    icon: ImageVector,
    contentDescriptionText: String,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) NokiaNaviKeyBlue else NokiaKeySurface,
        label = "dpad_key_bg"
    )

    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        border = BorderStroke(
            width = 2.dp,
            color = if (isPressed) NokiaNaviKeyBlueLight else NokiaKeyHighlight
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = NokiaKeyText
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 5.dp,
            pressedElevation = 1.dp
        ),
        modifier = modifier.semantics {
            contentDescription = contentDescriptionText
        }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(if (compact) 20.dp else 26.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 7.sp else 8.sp),
                maxLines = 1
            )
        }
    }
}
