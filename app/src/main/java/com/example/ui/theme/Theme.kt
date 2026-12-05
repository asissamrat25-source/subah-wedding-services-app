package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalLightColorScheme = lightColorScheme(
    primary = RoyalMaroon,
    onPrimary = Color.White,
    primaryContainer = RoyalRoseContainer,
    onPrimaryContainer = RoyalOnRoseContainer,
    secondary = WeddingGold,
    onSecondary = Color.White,
    secondaryContainer = WeddingGoldSoft,
    onSecondaryContainer = WeddingOnGoldContainer,
    tertiary = FestiveSindoor,
    onTertiary = Color.White,
    background = SilkIvory,
    onBackground = DeepMaroonInk,
    surface = SilkIvory,
    onSurface = DeepMaroonInk,
    surfaceVariant = SilkIvoryContainer,
    onSurfaceVariant = WarmEspressoInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = SilkIvoryLow,
    surfaceContainer = SilkIvoryContainer,
    surfaceContainerHigh = SilkIvoryHigh,
    outline = RoyalOutline,
    outlineVariant = Color(0xFFEBD9DC)
)

private val RoyalDarkColorScheme = darkColorScheme(
    primary = WeddingGoldBright,
    onPrimary = WeddingOnGoldContainer,
    primaryContainer = RoyalMaroonDark,
    onPrimaryContainer = WeddingGoldSoft,
    secondary = Color(0xFFF6A6B5),
    onSecondary = Color(0xFF4C0818),
    secondaryContainer = Color(0xFF5C1525),
    onSecondaryContainer = Color(0xFFFFDADF),
    tertiary = Color(0xFFFFB4A6),
    onTertiary = Color(0xFF5C140A),
    background = VelvetBg,
    onBackground = IvoryTextDark,
    surface = VelvetBg,
    onSurface = IvoryTextDark,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = DustyRoseInk,
    surfaceContainerLowest = Color(0xFF12080A),
    surfaceContainerLow = VelvetSurfaceLow,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = VelvetSurfaceHigh,
    outline = VelvetOutline,
    outlineVariant = Color(0xFF42282F)
)

val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShubhVivahTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoyalDarkColorScheme else RoyalLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = RoyalShapes,
        content = content
    )
}
