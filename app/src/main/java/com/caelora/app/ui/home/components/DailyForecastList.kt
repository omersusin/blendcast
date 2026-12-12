package com.caelora.app.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.caelora.app.data.model.DailyWeather
import com.caelora.app.ui.components.SectionHeader
import com.caelora.app.ui.components.ThinDivider
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.ui.components.weatherAccent
import com.caelora.app.ui.theme.BlendcastType
import com.caelora.app.util.DateUtils
import com.caelora.app.util.displayName
import com.caelora.app.util.formatTemp

@Composable
fun DailyForecastList(
    dailyData: List<DailyWeather>,
    modifier: Modifier = Modifier
) {
    if (dailyData.isEmpty()) return

    val weekMin = dailyData.minOf { it.tempMin }
    val weekMax = dailyData.maxOf { it.tempMax }

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "SEVEN DAYS",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = "Tap a day"
        )

        Spacer(modifier = Modifier.height(4.dp))

        dailyData.forEachIndexed { index, day ->
            DailyRow(
                day = day,
                weekMin = weekMin,
                weekMax = weekMax
            )
            if (index != dailyData.lastIndex) {
                ThinDivider(modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Composable
private fun DailyRow(
    day: DailyWeather,
    weekMin: Double,
    weekMax: Double
) {
    var expanded by remember { mutableStateOf(false) }
    val icon = getWeatherIcon(day.condition)
    val accent = weatherAccent(day.condition)
    val rain = day.precipitationProbability ?: 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.getDayName(day.date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(74.dp),
                maxLines = 1
            )

            Icon(
                imageVector = icon.icon,
                contentDescription = icon.description,
                modifier = Modifier.size(18.dp),
                tint = accent
            )

            Text(
                text = if (rain > 10) "$rain%" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .width(40.dp)
                    .padding(start = 6.dp)
            )

            RangeBar(
                startFraction = rangeFraction(day.tempMin, weekMin, weekMax),
                endFraction = rangeFraction(day.tempMax, weekMin, weekMax),
                accent = accent,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = day.tempMin.formatTemp(),
                style = BlendcastType.Numeric,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(38.dp)
            )
            Text(
                text = day.tempMax.formatTemp(),
                style = BlendcastType.Numeric,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.width(38.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()),
            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 74.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = day.description.ifEmpty { day.condition.displayName() },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    day.precipitationProbability?.let { probability ->
                        InlineFact(
                            icon = Icons.Rounded.WaterDrop,
                            text = "Rain $probability%"
                        )
                    }
                    day.sunrise?.let { sunrise ->
                        InlineFact(
                            icon = Icons.Rounded.WbSunny,
                            text = DateUtils.formatTime(sunrise)
                        )
                    }
                    day.sunset?.let { sunset ->
                        InlineFact(
                            icon = Icons.Rounded.WbTwilight,
                            text = DateUtils.formatTime(sunset)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineFact(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * The range bar is the one data graphic on the page: it shows where this day sits inside the
 * week without pretending to be a chart. Drawn on canvas so the endpoints stay exact.
 */
@Composable
private fun RangeBar(
    startFraction: Float,
    endFraction: Float,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val track = MaterialTheme.colorScheme.outlineVariant

    Canvas(
        modifier = modifier
            .height(8.dp)
            .padding(horizontal = 10.dp)
    ) {
        val barHeight = 4.dp.toPx()
        val top = (size.height - barHeight) / 2f
        val radius = CornerRadius(barHeight / 2f)
        val width = size.width

        drawRoundRect(
            color = track,
            topLeft = Offset(0f, top),
            size = Size(width, barHeight),
            cornerRadius = radius
        )

        val start = (startFraction * width).coerceIn(0f, width)
        val end = (endFraction * width).coerceIn(start, width)
        drawRoundRect(
            color = accent,
            topLeft = Offset(start, top),
            size = Size((end - start).coerceAtLeast(barHeight), barHeight),
            cornerRadius = radius
        )
    }
}

private fun rangeFraction(value: Double, min: Double, max: Double): Float {
    if (max <= min) return 0.5f
    return ((value - min) / (max - min)).toFloat().coerceIn(0f, 1f)
}
