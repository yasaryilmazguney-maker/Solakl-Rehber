package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SolakliLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = FjordBlueSecondary,
    onSecondary = OnFjordBlueSecondary,
    secondaryContainer = FjordBlueContainer,
    onSecondaryContainer = OnFjordBlueContainer,
    tertiary = WalnutAmberTertiary,
    onTertiary = OnWalnutAmberTertiary,
    tertiaryContainer = WalnutAmberContainer,
    onTertiaryContainer = OnWalnutAmberContainer,
    background = WarmLinenBackground,
    onBackground = OnWarmLinen,
    surface = WarmSurface,
    onSurface = OnWarmLinen,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OnWarmSurfaceVariant,
    surfaceContainerLow = WarmSurfaceContainerLow,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceContainerHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val SolakliDarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkOnEmeraldPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkOnEmeraldContainer,
    secondary = DarkFjordSecondary,
    onSecondary = DarkOnFjordSecondary,
    secondaryContainer = DarkFjordContainer,
    onSecondaryContainer = DarkOnFjordContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = DarkOnAmberTertiary,
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = DarkOnAmberContainer,
    background = PineNightBackground,
    onBackground = OnPineNight,
    surface = PineNightBackground,
    onSurface = OnPineNight,
    surfaceVariant = PineNightSurfaceVariant,
    onSurfaceVariant = OnPineNightSurfaceVariant,
    surfaceContainerLow = PineNightContainerLow,
    surfaceContainer = PineNightContainer,
    surfaceContainerHigh = PineNightContainerHigh,
    outline = PineNightOutline,
    outlineVariant = PineNightOutlineVariant
)

val SolakliShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SolakliRehberTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SolakliDarkColorScheme else SolakliLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SolakliTypography,
        shapes = SolakliShapes,
        content = content
    )
}
