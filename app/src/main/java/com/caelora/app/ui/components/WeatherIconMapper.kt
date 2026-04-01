package com.caelora.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.theme.WeatherColors

data class WeatherIcon(
    val icon: ImageVector,
    val tint: Color,
    val description: String
)

fun getWeatherIcon(condition: WeatherCondition): WeatherIcon {
    return when (condition) {
        WeatherCondition.CLEAR_DAY -> WeatherIcon(
            Icons.Rounded.WbSunny,
            Color(0xFFFFC107),
            "Clear sky"
        )
        WeatherCondition.CLEAR_NIGHT -> WeatherIcon(
            Icons.Rounded.NightsStay,
            Color(0xFFB0BEC5),
            "Clear night"
        )
        WeatherCondition.PARTLY_CLOUDY_DAY -> WeatherIcon(
            Icons.Rounded.WbCloudy,
            Color(0xFF90A4AE),
            "Partly cloudy"
        )
        WeatherCondition.PARTLY_CLOUDY_NIGHT -> WeatherIcon(
            Icons.Rounded.WbCloudy,
            Color(0xFF78909C),
            "Partly cloudy night"
        )
        WeatherCondition.CLOUDY -> WeatherIcon(
            Icons.Rounded.Cloud,
            Color(0xFF78909C),
            "Cloudy"
        )
        WeatherCondition.OVERCAST -> WeatherIcon(
            Icons.Rounded.Cloud,
            Color(0xFF607D8B),
            "Overcast"
        )
        WeatherCondition.DRIZZLE -> WeatherIcon(
            Icons.Rounded.Grain,
            Color(0xFF4FC3F7),
            "Drizzle"
        )
        WeatherCondition.LIGHT_RAIN -> WeatherIcon(
            Icons.Rounded.WaterDrop,
            Color(0xFF29B6F6),
            "Light rain"
        )
        WeatherCondition.RAIN -> WeatherIcon(
            Icons.Rounded.Umbrella,
            Color(0xFF0288D1),
            "Rain"
        )
        WeatherCondition.HEAVY_RAIN -> WeatherIcon(
            Icons.Rounded.Umbrella,
            Color(0xFF01579B),
            "Heavy rain"
        )
        WeatherCondition.THUNDERSTORM -> WeatherIcon(
            Icons.Rounded.FlashOn,
            Color(0xFFFF8F00),
            "Thunderstorm"
        )
        WeatherCondition.LIGHT_SNOW -> WeatherIcon(
            Icons.Rounded.AcUnit,
            Color(0xFF80DEEA),
            "Light snow"
        )
        WeatherCondition.SNOW -> WeatherIcon(
            Icons.Rounded.AcUnit,
            Color(0xFF4DD0E1),
            "Snow"
        )
        WeatherCondition.HEAVY_SNOW -> WeatherIcon(
            Icons.Rounded.AcUnit,
            Color(0xFFE0E0E0),
            "Heavy snow"
        )
        WeatherCondition.SLEET -> WeatherIcon(
            Icons.Rounded.Grain,
            Color(0xFF80CBC4),
            "Sleet"
        )
        WeatherCondition.FOG, WeatherCondition.MIST -> WeatherIcon(
            Icons.Rounded.Visibility,
            Color(0xFFBDBDBD),
            "Foggy"
        )
        WeatherCondition.HAZE -> WeatherIcon(
            Icons.Rounded.Visibility,
            Color(0xFFBCAAA4),
            "Hazy"
        )
        WeatherCondition.WINDY -> WeatherIcon(
            Icons.Rounded.Air,
            Color(0xFF81D4FA),
            "Windy"
        )
        WeatherCondition.UNKNOWN -> WeatherIcon(
            Icons.Rounded.Thermostat,
            Color(0xFFBDBDBD),
            "Unknown"
        )
    }
}
