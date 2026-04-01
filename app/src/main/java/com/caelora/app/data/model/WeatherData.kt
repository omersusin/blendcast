package com.caelora.app.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class WeatherCondition {
    CLEAR_DAY, CLEAR_NIGHT,
    PARTLY_CLOUDY_DAY, PARTLY_CLOUDY_NIGHT,
    CLOUDY, OVERCAST,
    DRIZZLE, LIGHT_RAIN, RAIN, HEAVY_RAIN,
    THUNDERSTORM,
    LIGHT_SNOW, SNOW, HEAVY_SNOW,
    SLEET,
    FOG, MIST, HAZE,
    WINDY,
    UNKNOWN
}

@Serializable
data class HourlyWeather(
    val time: String = "",
    val temperature: Double = 0.0,
    val condition: WeatherCondition = WeatherCondition.UNKNOWN,
    val precipitationProbability: Int? = null,
    val humidity: Int? = null,
    val windSpeed: Double? = null
)

@Serializable
data class DailyWeather(
    val date: String = "",
    val tempMin: Double = 0.0,
    val tempMax: Double = 0.0,
    val condition: WeatherCondition = WeatherCondition.UNKNOWN,
    val precipitationProbability: Int? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val description: String = ""
)

@Serializable
data class WeatherData(
    val providerName: String = "",
    val location: String = "",
    val temperature: Double? = null,
    val feelsLike: Double? = null,
    val tempMin: Double? = null,
    val tempMax: Double? = null,
    val humidity: Int? = null,
    val pressure: Double? = null,
    val windSpeed: Double? = null,
    val windDirection: Int? = null,
    val windGust: Double? = null,
    val visibility: Double? = null,
    val uvIndex: Double? = null,
    val cloudCover: Int? = null,
    val dewPoint: Double? = null,
    val condition: WeatherCondition = WeatherCondition.UNKNOWN,
    val description: String = "",
    val sunrise: String? = null,
    val sunset: String? = null,
    val hourlyForecast: List<HourlyWeather> = emptyList(),
    val dailyForecast: List<DailyWeather> = emptyList(),
    val fetchedAt: Long = 0L
)
