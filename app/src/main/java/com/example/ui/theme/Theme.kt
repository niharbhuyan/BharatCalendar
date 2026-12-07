package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BharatLightColorScheme = lightColorScheme(
    primary = SindoorPrimary,
    onPrimary = SindoorOnPrimary,
    primaryContainer = SindoorPrimaryContainer,
    onPrimaryContainer = SindoorOnPrimaryContainer,
    secondary = MarigoldSecondary,
    onSecondary = MarigoldOnSecondary,
    secondaryContainer = MarigoldSecondaryContainer,
    onSecondaryContainer = MarigoldOnSecondaryContainer,
    tertiary = PeacockTertiary,
    onTertiary = PeacockOnTertiary,
    tertiaryContainer = PeacockTertiaryContainer,
    onTertiaryContainer = PeacockOnTertiaryContainer,
    background = ParchmentBackground,
    onBackground = SandalwoodInk,
    surface = ParchmentSurface,
    onSurface = SandalwoodInk,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = WarmStoneOnSurfaceVariant,
    surfaceContainerLowest = ParchmentSurfaceContainerLowest,
    surfaceContainerLow = ParchmentSurfaceContainerLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceContainerHigh,
    surfaceContainerHighest = ParchmentSurfaceContainerHighest,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val BharatDarkColorScheme = darkColorScheme(
    primary = DarkSindoorPrimary,
    onPrimary = DarkSindoorOnPrimary,
    primaryContainer = DarkSindoorPrimaryContainer,
    onPrimaryContainer = DarkSindoorOnPrimaryContainer,
    secondary = DarkMarigoldSecondary,
    onSecondary = DarkMarigoldOnSecondary,
    secondaryContainer = DarkMarigoldSecondaryContainer,
    onSecondaryContainer = DarkMarigoldOnSecondaryContainer,
    tertiary = DarkPeacockTertiary,
    onTertiary = DarkPeacockOnTertiary,
    tertiaryContainer = DarkPeacockTertiaryContainer,
    onTertiaryContainer = DarkPeacockOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = ObsidianOnBackground,
    surface = ObsidianSurface,
    onSurface = ObsidianOnBackground,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLow = ObsidianSurfaceContainerLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant
)

val BharatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BharatDarkColorScheme else BharatLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BharatShapes,
        content = content
    )
}
