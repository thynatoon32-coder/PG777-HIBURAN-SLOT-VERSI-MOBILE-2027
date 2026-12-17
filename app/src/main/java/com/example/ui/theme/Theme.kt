package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val WinterArcadeColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = TextDarkIndigo,
    primaryContainer = RoyalBlueTop,
    onPrimaryContainer = Color.White,
    secondary = CyanGlow,
    onSecondary = WinterPanelDark,
    secondaryContainer = WinterPanelNavy,
    onSecondaryContainer = TextMutedIce,
    tertiary = EmeraldTop,
    onTertiary = WinterPanelDark,
    background = WinterSkyDeep,
    onBackground = SnowWhite,
    surface = WinterPanelDark,
    onSurface = SnowWhite,
    surfaceVariant = WinterPanelNavy,
    onSurfaceVariant = TextMutedIce,
    outline = GoldPrimary,
    error = BadgeRedTop,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WinterArcadeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WinterArcadeColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
