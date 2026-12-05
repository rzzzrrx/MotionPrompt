package com.motionprompt.byok.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MotionPromptDarkColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = Color.White,
    primaryContainer = AccentVioletContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = ObsidianBackground,
    secondaryContainer = AccentCyanContainer,
    onSecondaryContainer = AccentCyan,
    tertiary = SuccessEmerald,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = SurfaceLow,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    outline = BorderSubtle,
    outlineVariant = BorderSubtle,
    error = ErrorRose,
    onError = ObsidianBackground,
    errorContainer = ErrorRoseContainer,
    onErrorContainer = ErrorRose,
)

@Composable
fun MotionPromptTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MotionPromptDarkColorScheme,
        typography = MotionPromptTypography,
        content = content,
    )
}
