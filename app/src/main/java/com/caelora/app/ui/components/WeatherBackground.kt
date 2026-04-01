package com.caelora.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.theme.WeatherColors

data class WeatherGradient(
    val top: Color,
    val mid: Color,
    val bottom: Color
)

@Composable
fun WeatherBackground(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val gradient = getGradientForCondition(condition)

    val animatedTop by animateColorAsState(
        targetValue = gradient.top,
        animationSpec = tween(durationMillis = 1200),
        label = "top_color"
    )
    val animatedMid by animateColorAsState(
        targetValue = gradient.mid,
        animationSpec = tween(durationMillis = 1200),
        label = "mid_color"
    )
    val animatedBottom by animateColorAsState(
        targetValue = gradient.bottom,
        animationSpec = tween(durationMillis = 1200),
        label = "bottom_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(animatedTop, animatedMid, animatedBottom)
                )
            ),
        content = content
    )
}

private fun getGradientForCondition(condition: WeatherCondition): WeatherGradient {
    return when (condition) {
        WeatherCondition.CLEAR_DAY -> WeatherGradient(
            WeatherColors.SunnyTop, WeatherColors.SunnyMid, WeatherColors.SunnyBot
        )
        WeatherCondition.CLEAR_NIGHT -> WeatherGradient(
            WeatherColors.NightTop, WeatherColors.NightMid, WeatherColors.NightBot
        )
        WeatherCondition.PARTLY_CLOUDY_DAY -> WeatherGradient(
            WeatherColors.SunnyTop, WeatherColors.CloudyMid, WeatherColors.SunnyBot
        )
        WeatherCondition.PARTLY_CLOUDY_NIGHT -> WeatherGradient(
            WeatherColors.NightTop, WeatherColors.CloudyMid, WeatherColors.NightBot
        )
        WeatherCondition.CLOUDY, WeatherCondition.OVERCAST -> WeatherGradient(
            WeatherColors.CloudyTop, WeatherColors.CloudyMid, WeatherColors.CloudyBot
        )
        WeatherCondition.DRIZZLE, WeatherCondition.LIGHT_RAIN -> WeatherGradient(
            WeatherColors.CloudyTop, WeatherColors.RainyMid, WeatherColors.RainyBot
        )
        WeatherCondition.RAIN, WeatherCondition.HEAVY_RAIN -> WeatherGradient(
            WeatherColors.RainyTop, WeatherColors.RainyMid, WeatherColors.RainyBot
        )
        WeatherCondition.THUNDERSTORM -> WeatherGradient(
            WeatherColors.StormTop, WeatherColors.StormMid, WeatherColors.StormBot
        )
        WeatherCondition.LIGHT_SNOW, WeatherCondition.SNOW, WeatherCondition.HEAVY_SNOW -> WeatherGradient(
            WeatherColors.SnowyTop, WeatherColors.SnowyMid, WeatherColors.SnowyBot
        )
        WeatherCondition.SLEET -> WeatherGradient(
            WeatherColors.CloudyTop, WeatherColors.SnowyMid, WeatherColors.RainyBot
        )
        WeatherCondition.FOG, WeatherCondition.MIST, WeatherCondition.HAZE -> WeatherGradient(
            WeatherColors.FoggyTop, WeatherColors.FoggyMid, WeatherColors.FoggyBot
        )
        WeatherCondition.WINDY -> WeatherGradient(
            WeatherColors.SunnyTop, WeatherColors.CloudyMid, WeatherColors.CloudyBot
        )
        WeatherCondition.UNKNOWN -> WeatherGradient(
            WeatherColors.SunnyTop, WeatherColors.SunnyMid, WeatherColors.SunnyBot
        )
    }
}
