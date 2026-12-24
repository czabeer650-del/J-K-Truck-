package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val JKHighwayColorScheme = darkColorScheme(
    primary = SaffronGold,
    onPrimary = MidnightAbyss,
    primaryContainer = AmberSpec,
    onPrimaryContainer = MidnightAbyss,
    secondary = CrimsonBright,
    onSecondary = Color.White,
    secondaryContainer = CrimsonBadge,
    onSecondaryContainer = Color.White,
    tertiary = EmeraldCoinPlus,
    onTertiary = MidnightAbyss,
    tertiaryContainer = EmeraldStartBottom,
    onTertiaryContainer = SnowPeakWhite,
    background = AlpineNavy,
    onBackground = SnowPeakWhite,
    surface = SlateHighway,
    onSurface = SnowPeakWhite,
    surfaceVariant = SteelTwilight,
    onSurfaceVariant = SnowIce,
    outline = SkyBorderBlue,
    outlineVariant = MountainMist,
    error = DangerOrange,
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun JKHighwayTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JKHighwayColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
