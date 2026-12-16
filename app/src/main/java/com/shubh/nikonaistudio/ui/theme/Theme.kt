package com.shubh.nikonaistudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Nikon AI Studio always uses its own dark studio identity.
// Dynamic wallpaper colours are intentionally not used.
private val StudioDarkColors = darkColorScheme(
    primary = Gold500,
    onPrimary = Charcoal950,
    primaryContainer = Charcoal700,
    onPrimaryContainer = Gold300,
    inversePrimary = Gold700,
    secondary = Gold300,
    onSecondary = Charcoal950,
    secondaryContainer = Charcoal800,
    onSecondaryContainer = Gold300,
    tertiary = Gold500,
    onTertiary = Charcoal950,
    tertiaryContainer = Charcoal700,
    onTertiaryContainer = WarmWhite,
    background = Charcoal950,
    onBackground = WarmWhite,
    surface = Charcoal900,
    onSurface = WarmWhite,
    surfaceVariant = Charcoal800,
    onSurfaceVariant = MutedSand,
    surfaceTint = Gold500,
    inverseSurface = WarmWhite,
    inverseOnSurface = Charcoal900,
    error = ErrorCoral,
    onError = OnErrorDark,
    errorContainer = ColorErrorContainer,
    onErrorContainer = ErrorCoral,
    outline = Charcoal600,
    outlineVariant = Charcoal700,
    scrim = Charcoal950,
    surfaceBright = Charcoal800,
    surfaceDim = Charcoal950,
    surfaceContainerLowest = Charcoal950,
    surfaceContainerLow = Charcoal900,
    surfaceContainer = Charcoal850,
    surfaceContainerHigh = Charcoal800,
    surfaceContainerHighest = Charcoal700,
)

@Composable
fun NikonAIStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioDarkColors,
        typography = NikonTypography,
        content = content,
    )
}
