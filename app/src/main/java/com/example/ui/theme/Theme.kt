package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NokiaColorScheme = darkColorScheme(
    primary = LcdBackground,
    onPrimary = LcdInkDark,
    primaryContainer = LcdPixelOff,
    onPrimaryContainer = LcdInk,
    secondary = NokiaNaviKeyBlue,
    onSecondary = NokiaKeyText,
    tertiary = NokiaFaceplateSilver,
    onTertiary = NokiaBezelBlack,
    background = NokiaChassisDark,
    onBackground = NokiaKeyText,
    surface = NokiaChassisMid,
    onSurface = NokiaKeyText,
    surfaceVariant = NokiaKeySurface,
    onSurfaceVariant = NokiaFaceplateHighlight,
    outline = NokiaFaceplateShadow,
    error = NokiaRedAccent,
    onError = NokiaKeyText
)

@Composable
fun NokiaSnakeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NokiaColorScheme,
        typography = NokiaTypography,
        content = content
    )
}
