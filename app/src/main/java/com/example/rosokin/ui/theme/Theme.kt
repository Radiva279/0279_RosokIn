package com.example.rosokin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RosokInLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintBentoCard,
    onPrimaryContainer = EmeraldDeep,

    secondary = EmeraldDeep,
    onSecondary = Color.White,
    secondaryContainer = MintBentoCard,
    onSecondaryContainer = EmeraldDeep,

    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = MintBentoSoft,
    onTertiaryContainer = EmeraldDeep,

    background = MintCanvasBg,
    onBackground = Slate900,
    surface = SurfaceLight,
    onSurface = Slate900,
    surfaceVariant = MintBentoSoft,
    onSurfaceVariant = Slate600,

    outline = MintBorder,
    outlineVariant = Slate100,

    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed
)

@Composable
fun RosokInTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RosokInLightColorScheme,
        typography = Typography,
        content = content
    )
}