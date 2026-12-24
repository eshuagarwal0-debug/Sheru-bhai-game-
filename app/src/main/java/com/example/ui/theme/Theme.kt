package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SheruDarkScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianNavy,
    primaryContainer = BronzeShadow,
    onPrimaryContainer = SoftGoldGlow,
    secondary = CoastalTeal,
    onSecondary = ObsidianNavy,
    secondaryContainer = ElevatedNavy,
    onSecondaryContainer = IvoryWhite,
    tertiary = SunsetAmber,
    onTertiary = ObsidianNavy,
    background = ObsidianNavy,
    onBackground = IvoryWhite,
    surface = MidnightSlate,
    onSurface = IvoryWhite,
    surfaceVariant = ElevatedNavy,
    onSurfaceVariant = PearlMuted,
    outline = GlassStroke,
    error = CrimsonAccent,
    onError = IvoryWhite
)

@Composable
fun SheruBhaiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SheruDarkScheme,
        typography = SheruTypography,
        content = content
    )
}
