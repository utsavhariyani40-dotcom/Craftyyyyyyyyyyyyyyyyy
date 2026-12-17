package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JarvisHudColorScheme = darkColorScheme(
    primary = HudCyan,
    onPrimary = HudDeepSpace,
    primaryContainer = HudSurfaceElevated,
    onPrimaryContainer = HudCyanSoft,
    secondary = HudCyanMuted,
    onSecondary = HudTextPrimary,
    secondaryContainer = HudUserBubble,
    onSecondaryContainer = HudTextPrimary,
    tertiary = IronEyeRed,
    onTertiary = HudTextPrimary,
    background = HudDeepSpace,
    onBackground = HudTextPrimary,
    surface = HudSurface,
    onSurface = HudTextPrimary,
    surfaceVariant = HudNavyDark,
    onSurfaceVariant = HudTextSecondary,
    outline = HudBorder,
    outlineVariant = HudGridLine,
    error = HudErrorRed,
    onError = HudDeepSpace
)

private val JarvisShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun JarvisTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisHudColorScheme,
        typography = JarvisTypography,
        shapes = JarvisShapes,
        content = content
    )
}
