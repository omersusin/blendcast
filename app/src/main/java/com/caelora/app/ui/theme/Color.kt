package com.caelora.app.ui.theme

import androidx.compose.ui.graphics.Color

// Light scheme
val Primary = Color(0xFF3B82F6)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFFD6E4FF)
val OnPrimaryContainer = Color(0xFF001B3F)

val Secondary = Color(0xFFF59E0B)
val OnSecondary = Color(0xFFFFFFFF)
val SecondaryContainer = Color(0xFFFFF3D6)
val OnSecondaryContainer = Color(0xFF2D1600)

val Tertiary = Color(0xFF10B981)
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFFD1FAE5)
val OnTertiaryContainer = Color(0xFF002114)

val Error = Color(0xFFEF4444)
val OnError = Color(0xFFFFFFFF)
val ErrorContainer = Color(0xFFFEE2E2)
val OnErrorContainer = Color(0xFF410002)

val Background = Color(0xFFF8FAFC)
val OnBackground = Color(0xFF0F172A)
val Surface = Color(0xFFFFFFFF)
val OnSurface = Color(0xFF0F172A)
val SurfaceVariant = Color(0xFFF1F5F9)
val OnSurfaceVariant = Color(0xFF475569)
val Outline = Color(0xFFCBD5E1)
val OutlineVariant = Color(0xFFE2E8F0)
val SurfaceTint = Primary

// Dark scheme
val PrimaryDark = Color(0xFF93C5FD)
val OnPrimaryDark = Color(0xFF002E6E)
val PrimaryContainerDark = Color(0xFF1D4ED8)
val OnPrimaryContainerDark = Color(0xFFD6E4FF)

val SecondaryDark = Color(0xFFFCD34D)
val OnSecondaryDark = Color(0xFF3F2500)
val SecondaryContainerDark = Color(0xFF78350F)
val OnSecondaryContainerDark = Color(0xFFFFF3D6)

val TertiaryDark = Color(0xFF6EE7B7)
val OnTertiaryDark = Color(0xFF003822)
val TertiaryContainerDark = Color(0xFF065F46)
val OnTertiaryContainerDark = Color(0xFFD1FAE5)

val ErrorDark = Color(0xFFFCA5A5)
val OnErrorDark = Color(0xFF690003)
val ErrorContainerDark = Color(0xFF991B1B)
val OnErrorContainerDark = Color(0xFFFEE2E2)

val BackgroundDark = Color(0xFF0F172A)
val OnBackgroundDark = Color(0xFFE2E8F0)
val SurfaceDark = Color(0xFF1E293B)
val OnSurfaceDark = Color(0xFFE2E8F0)
val SurfaceVariantDark = Color(0xFF334155)
val OnSurfaceVariantDark = Color(0xFFCBD5E1)
val OutlineDark = Color(0xFF475569)
val OutlineVariantDark = Color(0xFF334155)
val SurfaceTintDark = PrimaryDark

object WeatherColors {
    // Sunny / Clear Day
    val SunnyTop = Color(0xFF1E88E5)
    val SunnyMid = Color(0xFF42A5F5)
    val SunnyBot = Color(0xFF90CAF9)

    // Clear Night
    val NightTop = Color(0xFF0D1B2A)
    val NightMid = Color(0xFF1B2838)
    val NightBot = Color(0xFF1A237E)

    // Cloudy
    val CloudyTop = Color(0xFF546E7A)
    val CloudyMid = Color(0xFF78909C)
    val CloudyBot = Color(0xFF90A4AE)

    // Rainy
    val RainyTop = Color(0xFF263238)
    val RainyMid = Color(0xFF37474F)
    val RainyBot = Color(0xFF455A64)

    // Storm
    val StormTop = Color(0xFF1A1A2E)
    val StormMid = Color(0xFF16213E)
    val StormBot = Color(0xFF0F3460)

    // Snowy
    val SnowyTop = Color(0xFF90A4AE)
    val SnowyMid = Color(0xFFB0BEC5)
    val SnowyBot = Color(0xFFCFD8DC)

    // Foggy
    val FoggyTop = Color(0xFF78909C)
    val FoggyMid = Color(0xFF9E9E9E)
    val FoggyBot = Color(0xFFBDBDBD)

    // Temperature gradient
    val TempFreezing = Color(0xFF7C4DFF)
    val TempCold = Color(0xFF2196F3)
    val TempCool = Color(0xFF26C6DA)
    val TempMild = Color(0xFF66BB6A)
    val TempWarm = Color(0xFFFFC107)
    val TempHot = Color(0xFFFF5722)
    val TempExtreme = Color(0xFFD50000)

    // Glass morphism
    val GlassLight = Color(0x55FFFFFF)
    val GlassBorderLight = Color(0x33FFFFFF)
    val GlassDark = Color(0x44000000)
    val GlassBorderDark = Color(0x22FFFFFF)
}
