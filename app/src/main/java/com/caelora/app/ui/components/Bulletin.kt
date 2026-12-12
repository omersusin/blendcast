package com.caelora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.theme.BlendcastType
import com.caelora.app.ui.theme.WeatherAccent
import kotlin.math.ceil

/**
 * The only place a condition becomes a colour. Everything else stays on theme roles.
 */
@Composable
fun weatherAccent(condition: WeatherCondition): Color {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (condition) {
        WeatherCondition.CLEAR_DAY,
        WeatherCondition.PARTLY_CLOUDY_DAY,
        WeatherCondition.WINDY -> if (isDark) WeatherAccent.SunDark else WeatherAccent.SunLight

        WeatherCondition.CLEAR_NIGHT,
        WeatherCondition.PARTLY_CLOUDY_NIGHT -> if (isDark) WeatherAccent.NightDark else WeatherAccent.NightLight

        WeatherCondition.DRIZZLE,
        WeatherCondition.LIGHT_RAIN,
        WeatherCondition.RAIN,
        WeatherCondition.HEAVY_RAIN -> if (isDark) WeatherAccent.RainDark else WeatherAccent.RainLight

        WeatherCondition.THUNDERSTORM -> if (isDark) WeatherAccent.StormDark else WeatherAccent.StormLight

        WeatherCondition.LIGHT_SNOW,
        WeatherCondition.SNOW,
        WeatherCondition.HEAVY_SNOW,
        WeatherCondition.SLEET -> if (isDark) WeatherAccent.SnowDark else WeatherAccent.SnowLight

        WeatherCondition.CLOUDY,
        WeatherCondition.OVERCAST,
        WeatherCondition.FOG,
        WeatherCondition.MIST,
        WeatherCondition.HAZE,
        WeatherCondition.UNKNOWN -> if (isDark) WeatherAccent.FogDark else WeatherAccent.FogLight
    }
}

/**
 * One shared silhouette for the sky glyph. A shape library shape is decorative here: it is the
 * weather mark, not a container for reading text. Keeping one shape across conditions is what
 * makes it read as a mark instead of a gimmick.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WeatherGlyph(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp
) {
    val shape = MaterialShapes.Cookie9Sided.toShape()
    val accent = weatherAccent(condition)
    val icon = getWeatherIcon(condition)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size)
                .background(color = accent.copy(alpha = 0.16f), shape = shape)
        )
        Icon(
            imageVector = icon.icon,
            contentDescription = icon.description,
            modifier = Modifier.size(size * 0.42f),
            tint = accent
        )
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Text(
        text = text,
        modifier = modifier,
        style = BlendcastType.SectionLabel,
        color = color
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionLabel(text = title)
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ThinDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
fun WeatherGlyph(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp
) {
    val accent = weatherAccent(condition)
    val icon = getWeatherIcon(condition)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size)
                .background(color = accent.copy(alpha = 0.16f), shape = GlyphShape)
        )
        Icon(
            imageVector = icon.icon,
            contentDescription = icon.description,
            modifier = Modifier.size(size * 0.42f),
            tint = accent
        )
    }
}

/**
 * Five segments, filled by confidence. Segments read faster than a percentage at a glance and
 * stay legible without colour.
 */
@Composable
fun ConfidenceMeter(
    confidence: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
) {
    val filled = ceil(confidence.coerceIn(0, 100) / 20f).toInt()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .weight(1f)
                    .background(
                        color = if (index < filled) activeColor else trackColor,
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}
