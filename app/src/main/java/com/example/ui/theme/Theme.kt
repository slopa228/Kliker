package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AnimalClickerDarkColorScheme = darkColorScheme(
    primary = CoinGold,
    onPrimary = ObsidianBg,
    primaryContainer = SurfaceCardHigh,
    onPrimaryContainer = CoinGoldBright,
    secondary = EmeraldAccent,
    onSecondary = ObsidianBg,
    secondaryContainer = SurfaceCard,
    onSecondaryContainer = TextPrimary,
    tertiary = VioletAccent,
    onTertiary = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfacePanel,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceStroke,
    error = DangerRed,
    onError = TextPrimary
)

@Composable
fun AnimalClickerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AnimalClickerDarkColorScheme,
        typography = Typography,
        content = content
    )
}
