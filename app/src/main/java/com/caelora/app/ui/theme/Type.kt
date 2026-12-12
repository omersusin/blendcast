package com.caelora.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.caelora.app.R

/*
 * Typefaces: Fraunces for the brand voice (display, headline, title large), Instrument Sans
 * for everything you actually read (body, label, title medium/small). M3 splits the scale into
 * a Brand slot and a Plain slot for exactly this.
 *
 * Both are variable fonts, so the optical size axis is pinned per slot instead of shipping a
 * dozen static files. displayLarge is set at opsz 96, headlines at opsz 36.
 */
private val FrauncesDisplay = FontFamily(
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontStyle.Normal,
            FontVariation.Setting("opsz", 96f)
        )
    ),
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontStyle.Normal,
            FontVariation.Setting("opsz", 96f)
        )
    )
)

private val FrauncesHeadline = FontFamily(
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontStyle.Normal,
            FontVariation.Setting("opsz", 36f)
        )
    ),
    Font(
        resId = R.font.fraunces,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontStyle.Normal,
            FontVariation.Setting("opsz", 36f)
        )
    )
)

private val InstrumentSans = FontFamily(
    Font(
        resId = R.font.instrument_sans,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400), FontStyle.Normal)
    ),
    Font(
        resId = R.font.instrument_sans,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500), FontStyle.Normal)
    ),
    Font(
        resId = R.font.instrument_sans,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600), FontStyle.Normal)
    ),
    Font(
        resId = R.font.instrument_sans,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700), FontStyle.Normal)
    )
)

private fun brand(
    size: Int,
    lineHeight: Int,
    tracking: Double,
    weight: FontWeight
) = TextStyle(
    fontFamily = FrauncesDisplay,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp
)

private fun brandHeadline(
    size: Int,
    lineHeight: Int,
    tracking: Double,
    weight: FontWeight
) = TextStyle(
    fontFamily = FrauncesHeadline,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp
)

private fun plain(
    size: Int,
    lineHeight: Int,
    tracking: Double,
    weight: FontWeight
) = TextStyle(
    fontFamily = InstrumentSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp
)

/**
 * Baseline + emphasized pairs follow the published M3 values exactly: same size and line
 * height, only weight and tracking change. Components do not use the emphasized set on their
 * own, so screens opt in per element (see [BlendcastType]).
 */
val BlendcastTypography: Typography = Typography(fontFamily = InstrumentSans).copy(
    displayLarge = brand(57, 64, -0.2, FontWeight.Normal),
    displayLargeEmphasized = brand(57, 64, 0.0, FontWeight.Medium),
    displayMedium = brand(45, 52, 0.0, FontWeight.Normal),
    displayMediumEmphasized = brand(45, 52, 0.0, FontWeight.Medium),
    displaySmall = brand(36, 44, 0.0, FontWeight.Normal),
    displaySmallEmphasized = brand(36, 44, 0.0, FontWeight.Medium),

    headlineLarge = brandHeadline(32, 40, 0.0, FontWeight.Normal),
    headlineLargeEmphasized = brandHeadline(32, 40, 0.0, FontWeight.Medium),
    headlineMedium = brandHeadline(28, 36, 0.0, FontWeight.Normal),
    headlineMediumEmphasized = brandHeadline(28, 36, 0.0, FontWeight.Medium),
    headlineSmall = brandHeadline(24, 32, 0.0, FontWeight.Normal),
    headlineSmallEmphasized = brandHeadline(24, 32, 0.0, FontWeight.Medium),

    titleLarge = brandHeadline(22, 28, 0.0, FontWeight.Normal),
    titleLargeEmphasized = brandHeadline(22, 28, 0.0, FontWeight.Medium),
    titleMedium = plain(16, 24, 0.2, FontWeight.Medium),
    titleMediumEmphasized = plain(16, 24, 0.15, FontWeight.Bold),
    titleSmall = plain(14, 20, 0.1, FontWeight.Medium),
    titleSmallEmphasized = plain(14, 20, 0.1, FontWeight.Bold),

    bodyLarge = plain(16, 24, 0.5, FontWeight.Normal),
    bodyLargeEmphasized = plain(16, 24, 0.15, FontWeight.Medium),
    bodyMedium = plain(14, 20, 0.2, FontWeight.Normal),
    bodyMediumEmphasized = plain(14, 20, 0.25, FontWeight.Medium),
    bodySmall = plain(12, 16, 0.4, FontWeight.Normal),
    bodySmallEmphasized = plain(12, 16, 0.4, FontWeight.Medium),

    labelLarge = plain(14, 20, 0.1, FontWeight.Medium),
    labelLargeEmphasized = plain(14, 20, 0.1, FontWeight.Bold),
    labelMedium = plain(12, 16, 0.5, FontWeight.Medium),
    labelMediumEmphasized = plain(12, 16, 0.5, FontWeight.Bold),
    labelSmall = plain(11, 16, 0.5, FontWeight.Medium),
    labelSmallEmphasized = plain(11, 16, 0.5, FontWeight.Bold)
)

/**
 * Styles that are not part of the M3 scale.
 *
 * M3 allows editorial treatments to leave the scale for hero moments, and the temperature is
 * this product's hero. Everything else uses the tokens above.
 */
object BlendcastType {
    /** The current temperature. 96sp, optically tracked tight, tabular figures. */
    val Temperature = TextStyle(
        fontFamily = FrauncesDisplay,
        fontWeight = FontWeight.Normal,
        fontSize = 96.sp,
        lineHeight = 92.sp,
        letterSpacing = (-3).sp,
        fontFeatureSettings = "tnum"
    )

    /** The AI verdict: an editorial statement, not body copy. */
    val Verdict = TextStyle(
        fontFamily = FrauncesHeadline,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp
    )

    /** Small caps-ish section label. Baseline labelMedium with wider tracking. */
    val SectionLabel = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.6.sp
    )

    /** Numbers that sit in columns (hourly, daily): tabular so they stop dancing. */
    val Numeric = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    )

    /** The temperature inside the hero, sized to sit next to [Temperature]. */
    val BigNumeric = TextStyle(
        fontFamily = InstrumentSans,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    )
}
