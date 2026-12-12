package com.caelora.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = SeaInk,
    onPrimary = PaperLowest,
    primaryContainer = SeaInkContainer,
    onPrimaryContainer = OnSeaInkContainer,

    secondary = Ochre,
    onSecondary = PaperLowest,
    secondaryContainer = OchreContainer,
    onSecondaryContainer = OnOchreContainer,

    tertiary = Dusk,
    onTertiary = PaperLowest,
    tertiaryContainer = DuskContainer,
    onTertiaryContainer = OnDuskContainer,

    error = Rust,
    onError = PaperLowest,
    errorContainer = RustContainer,
    onErrorContainer = OnRustContainer,

    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperVariant,
    onSurfaceVariant = InkMuted,

    surfaceDim = PaperDim,
    surfaceBright = PaperLowest,
    surfaceContainerLowest = PaperLowest,
    surfaceContainerLow = PaperLow,
    surfaceContainer = PaperContainer,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = PaperHighest,

    outline = HairlineStrong,
    outlineVariant = Hairline,

    inverseSurface = InkInverse,
    inverseOnSurface = PaperInverse,
    inversePrimary = NightPrimary,

    scrim = Ink
)

private val DarkScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightOnPrimaryContainer,

    secondary = NightSecondary,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightOnSecondaryContainer,

    tertiary = NightTertiary,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,

    error = NightError,
    onError = NightOnError,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightOnErrorContainer,

    background = Night,
    onBackground = NightInk,
    surface = Night,
    onSurface = NightInk,
    surfaceVariant = NightVariant,
    onSurfaceVariant = NightInkMuted,

    surfaceDim = NightDim,
    surfaceBright = NightHighest,
    surfaceContainerLowest = NightLowest,
    surfaceContainerLow = NightLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,

    outline = NightHairlineStrong,
    outlineVariant = NightHairline,

    inverseSurface = NightInverse,
    inverseOnSurface = NightInverseInk,
    inversePrimary = SeaInk,

    scrim = NightInk
)

@Composable
fun BlendcastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = BlendcastShapes,
        typography = BlendcastTypography,
        content = content
    )
}
