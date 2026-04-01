package com.caelora.app.data.model

data class WeatherReport(
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val currentTemp: Double = 0.0,
    val feelsLike: Double = 0.0,
    val tempMin: Double = 0.0,
    val tempMax: Double = 0.0,
    val condition: WeatherCondition = WeatherCondition.UNKNOWN,
    val description: String = "",
    val humidity: Int = 0,
    val pressure: Double = 0.0,
    val windSpeed: Double = 0.0,
    val windDirection: Int = 0,
    val visibility: Double = 0.0,
    val uvIndex: Double = 0.0,
    val cloudCover: Int = 0,
    val dewPoint: Double? = null,
    val sunrise: String = "",
    val sunset: String = "",
    val hourlyForecast: List<HourlyWeather> = emptyList(),
    val dailyForecast: List<DailyWeather> = emptyList(),
    val aiSummary: String = "",
    val aiRecommendations: List<String> = emptyList(),
    val providerData: List<WeatherData> = emptyList(),
    val confidenceScore: Int = 0
)
