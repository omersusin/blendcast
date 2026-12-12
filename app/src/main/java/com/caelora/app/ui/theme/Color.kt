package com.caelora.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Blendcast palette: "Atlas".
 *
 * Paper and ink first, weather second. Surfaces are warm neutrals; the condition never paints
 * the whole screen, it only marks the few places where the sky matters (the glyph, the range
 * bars, the confidence meter). Contrast pairs are checked for WCAG AA.
 */

// Light
val Ink = Color(0xFF1B1C17)
val Paper = Color(0xFFFBF7ED)
val SeaInk = Color(0xFF1E5A6B)
val SeaInkContainer = Color(0xFFB6E7F5)
val OnSeaInkContainer = Color(0xFF00202A)
val Ochre = Color(0xFF8A5A16)
val OchreContainer = Color(0xFFFFDDB4)
val OnOchreContainer = Color(0xFF2C1700)
val Dusk = Color(0xFF5B5D8E)
val DuskContainer = Color(0xFFE1E0FF)
val OnDuskContainer = Color(0xFF181A3F)
val Rust = Color(0xFFB3261E)
val RustContainer = Color(0xFFF9DEDC)
val OnRustContainer = Color(0xFF410E0B)

val PaperLowest = Color(0xFFFFFFFF)
val PaperLow = Color(0xFFF8F4E9)
val PaperContainer = Color(0xFFF2EEE2)
val PaperHigh = Color(0xFFECE8DB)
val PaperHighest = Color(0xFFE6E2D4)
val PaperVariant = Color(0xFFE2DFD2)
val PaperDim = Color(0xFFDBD7CA)
val InkMuted = Color(0xFF46483E)
val Hairline = Color(0xFFC9C6B8)
val HairlineStrong = Color(0xFF76786C)
val InkInverse = Color(0xFF30312A)
val PaperInverse = Color(0xFFF3F0E5)

// Dark
val Night = Color(0xFF12140F)
val NightInk = Color(0xFFE5E2D6)
val NightPrimary = Color(0xFF8FD3E3)
val NightOnPrimary = Color(0xFF00363F)
val NightPrimaryContainer = Color(0xFF00505F)
val NightOnPrimaryContainer = Color(0xFFB6E7F5)
val NightSecondary = Color(0xFFF1BE77)
val NightOnSecondary = Color(0xFF4A2800)
val NightSecondaryContainer = Color(0xFF6A3E00)
val NightOnSecondaryContainer = Color(0xFFFFDDB4)
val NightTertiary = Color(0xFFC4C3F6)
val NightOnTertiary = Color(0xFF2D2F52)
val NightTertiaryContainer = Color(0xFF434671)
val NightOnTertiaryContainer = Color(0xFFE1E0FF)
val NightError = Color(0xFFFFB4AB)
val NightOnError = Color(0xFF690005)
val NightErrorContainer = Color(0xFF93000A)
val NightOnErrorContainer = Color(0xFFFFDAD6)

val NightLowest = Color(0xFF0D0F0A)
val NightLow = Color(0xFF1A1C16)
val NightContainer = Color(0xFF1E201A)
val NightHigh = Color(0xFF282A23)
val NightHighest = Color(0xFF33352D)
val NightVariant = Color(0xFF46483E)
val NightDim = Color(0xFF0A0B07)
val NightInkMuted = Color(0xFFC6C8BB)
val NightHairline = Color(0xFF46483E)
val NightHairlineStrong = Color(0xFF909284)
val NightInverse = Color(0xFFE5E2D6)
val NightInverseInk = Color(0xFF30312A)

/** Weather accents, used for glyphs, meters and range bars — never as text backgrounds. */
object WeatherAccent {
    val SunLight = Color(0xFF935000)
    val RainLight = Color(0xFF2F6F86)
    val StormLight = Color(0xFF574A8C)
    val SnowLight = Color(0xFF4F6B7A)
    val FogLight = Color(0xFF5E6155)
    val NightLight = Color(0xFF3B4A78)

    val SunDark = Color(0xFFF2BE77)
    val RainDark = Color(0xFF8FD3E3)
    val StormDark = Color(0xFFC4C3F6)
    val SnowDark = Color(0xFFB8D4E0)
    val FogDark = Color(0xFFC6C8BB)
    val NightDark = Color(0xFFAEB9E8)
}

/**
 * Legacy gradient / glass tokens. Screens that still use the old full-bleed background read
 * from here. They go away as each screen moves to the Atlas layout.
 */
object WeatherColors {
    val SunnyTop = Color(0xFF1E88E5)
    val SunnyMid = Color(0xFF42A5F5)
    val SunnyBot = Color(0xFF90CAF9)

    val NightTop = Color(0xFF0D1B2A)
    val NightMid = Color(0xFF1B2838)
    val NightBot = Color(0xFF1A237E)

    val CloudyTop = Color(0xFF546E7A)
    val CloudyMid = Color(0xFF78909C)
    val CloudyBot = Color(0xFF90A4AE)

    val RainyTop = Color(0xFF263238)
    val RainyMid = Color(0xFF37474F)
    val RainyBot = Color(0xFF455A64)

    val StormTop = Color(0xFF1A1A2E)
    val StormMid = Color(0xFF16213E)
    val StormBot = Color(0xFF0F3460)

    val SnowyTop = Color(0xFF90A4AE)
    val SnowyMid = Color(0xFFB0BEC5)
    val SnowyBot = Color(0xFFCFD8DC)

    val FoggyTop = Color(0xFF78909C)
    val FoggyMid = Color(0xFF9E9E9E)
    val FoggyBot = Color(0xFFBDBDBD)

    val TempFreezing = Color(0xFF7C4DFF)
    val TempCold = Color(0xFF2196F3)
    val TempCool = Color(0xFF26C6DA)
    val TempMild = Color(0xFF66BB6A)
    val TempWarm = Color(0xFFFFC107)
    val TempHot = Color(0xFFFF5722)
    val TempExtreme = Color(0xFFD50000)

    val GlassLight = Color(0x55FFFFFF)
    val GlassBorderLight = Color(0x33FFFFFF)
    val GlassDark = Color(0x44000000)
    val GlassBorderDark = Color(0x22FFFFFF)
}
