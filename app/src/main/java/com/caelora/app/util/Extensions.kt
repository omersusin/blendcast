package com.caelora.app.util

import androidx.compose.ui.graphics.Color
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.theme.WeatherColors
import java.util.Locale
import kotlin.math.roundToInt

fun Double.formatTemp(): String = "${roundToInt()}°"

fun Double.formatTempUnit(): String = "${roundToInt()}°C"

fun Double.formatWind(): String = String.format(Locale.ROOT, "%.1f m/s", this)

fun Double.formatPressure(): String = "${roundToInt()} hPa"

fun Double.formatVisibility(): String =
    if (this >= 1.0) String.format(Locale.ROOT, "%.1f km", this)
    else "${(this * 1000).roundToInt()} m"

fun Int.formatPercent(): String = "$this%"

fun Double.temperatureColor(): Color = when {
    this < -10 -> WeatherColors.TempFreezing
    this < 0 -> WeatherColors.TempCold
    this < 10 -> WeatherColors.TempCool
    this < 20 -> WeatherColors.TempMild
    this < 30 -> WeatherColors.TempWarm
    this < 40 -> WeatherColors.TempHot
    else -> WeatherColors.TempExtreme
}

fun WeatherCondition.displayName(): String =
    name.replace("_", " ").lowercase()
        .replaceFirstChar { it.uppercase() }

fun WeatherCondition.isNight(): Boolean =
    this == WeatherCondition.CLEAR_NIGHT || this == WeatherCondition.PARTLY_CLOUDY_NIGHT

fun WeatherCondition.icon(): String = when (this) {
    WeatherCondition.CLEAR_DAY -> "☀️"
    WeatherCondition.CLEAR_NIGHT -> "🌙"
    WeatherCondition.PARTLY_CLOUDY_DAY -> "⛅"
    WeatherCondition.PARTLY_CLOUDY_NIGHT -> "☁️"
    WeatherCondition.CLOUDY, WeatherCondition.OVERCAST -> "☁️"
    WeatherCondition.DRIZZLE, WeatherCondition.LIGHT_RAIN -> "🌦️"
    WeatherCondition.RAIN -> "🌧️"
    WeatherCondition.HEAVY_RAIN -> "🌧️"
    WeatherCondition.THUNDERSTORM -> "⛈️"
    WeatherCondition.LIGHT_SNOW -> "🌨️"
    WeatherCondition.SNOW, WeatherCondition.HEAVY_SNOW -> "❄️"
    WeatherCondition.SLEET -> "🌨️"
    WeatherCondition.FOG, WeatherCondition.MIST, WeatherCondition.HAZE -> "🌫️"
    WeatherCondition.WINDY -> "💨"
    WeatherCondition.UNKNOWN -> "🌡️"
}

fun String.capitalizeWords(): String =
    split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { it.uppercase() }
    }
