package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CosmicDarkColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    secondary = AccentGreenGlow,
    tertiary = DeepSlate,
    background = CarbonBlack,
    surface = DarkCardBg,
    onPrimary = CarbonBlack,
    onSecondary = CarbonBlack,
    onBackground = TextWhite,
    onSurface = TextWhite,
    outline = GlassBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicDarkColorScheme,
        typography = Typography,
        content = content
    )
}
