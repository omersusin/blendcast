package com.caelora.app.data.repository

import com.caelora.app.data.local.dao.ProviderDao
import com.caelora.app.data.model.DailyWeather
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import com.caelora.app.data.model.WeatherReport
import com.caelora.app.data.remote.ai.AiService
import com.caelora.app.data.remote.ai.models.AiResponse
import com.caelora.app.data.remote.scraper.WeatherScraper
import com.caelora.app.data.model.AiConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val scraper: WeatherScraper,
    private val aiService: AiService,
    private val providerDao: ProviderDao
) {
    suspend fun getWeatherReport(
        lat: Double,
        lon: Double,
        cityName: String,
        aiConfig: AiConfig
    ): WeatherReport {
        val providerDataList = fetchAllProviders(lat, lon, cityName)

        val aiResponse = if (aiConfig.isConfigured && providerDataList.isNotEmpty()) {
            try {
                aiService.analyzeWeather(aiConfig, providerDataList, cityName)
            } catch (e: Exception) {
                null
            }
        } else null

        return buildReport(cityName, providerDataList, aiResponse)
    }

    private suspend fun fetchAllProviders(
        lat: Double,
        lon: Double,
        cityName: String
    ): List<WeatherData> = coroutineScope {
        val enabledProviders = providerDao.getAllProvidersList()
            .filter { it.isEnabled }

        val deferredResults = enabledProviders.map { provider ->
            async {
                when (provider.name) {
                    "Open-Meteo" -> scraper.fetchOpenMeteo(lat, lon)
                    "wttr.in" -> scraper.fetchWttr(cityName)
                    "Yr.no (MET Norway)" -> scraper.fetchYrNo(lat, lon)
                    else -> scraper.fetchFromCustomUrl(
                        provider.name, provider.url, lat, lon, cityName
                    )
                }
            }
        }

        deferredResults.awaitAll().filterNotNull()
    }

    private fun buildReport(
        location: String,
        dataList: List<WeatherData>,
        aiResponse: AiResponse?
    ): WeatherReport {
        if (dataList.isEmpty()) {
            return WeatherReport(location = location)
        }

        val avgTemp = aiResponse?.consolidatedTemp
            ?: dataList.mapNotNull { it.temperature }.average().takeIf { !it.isNaN() } ?: 0.0

        val avgFeelsLike = aiResponse?.consolidatedFeelsLike
            ?: dataList.mapNotNull { it.feelsLike }.average().takeIf { !it.isNaN() } ?: avgTemp

        val avgHumidity = aiResponse?.consolidatedHumidity
            ?: dataList.mapNotNull { it.humidity }.average().takeIf { !it.isNaN() }?.toInt() ?: 0

        val avgWind = aiResponse?.consolidatedWind
            ?: dataList.mapNotNull { it.windSpeed }.average().takeIf { !it.isNaN() } ?: 0.0

        val avgPressure = dataList.mapNotNull { it.pressure }.average().takeIf { !it.isNaN() } ?: 0.0
        val avgVisibility = dataList.mapNotNull { it.visibility }.average().takeIf { !it.isNaN() } ?: 0.0
        val avgUv = dataList.mapNotNull { it.uvIndex }.average().takeIf { !it.isNaN() } ?: 0.0
        val avgCloud = dataList.mapNotNull { it.cloudCover }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        val windDir = dataList.mapNotNull { it.windDirection }.firstOrNull() ?: 0
        val dewPoint = dataList.mapNotNull { it.dewPoint }.average().takeIf { !it.isNaN() }

        val condition = aiResponse?.consolidatedCondition?.let { mapStringCondition(it) }
            ?: dataList.map { it.condition }.groupBy { it }
                .maxByOrNull { it.value.size }?.key
            ?: WeatherCondition.UNKNOWN

        val tempMin = dataList.flatMap { it.dailyForecast.take(1) }
            .minOfOrNull { it.tempMin }
            ?: dataList.mapNotNull { it.tempMin }.minOrNull()
            ?: avgTemp - 3

        val tempMax = dataList.flatMap { it.dailyForecast.take(1) }
            .maxOfOrNull { it.tempMax }
            ?: dataList.mapNotNull { it.tempMax }.maxOrNull()
            ?: avgTemp + 3

        val bestHourly = dataList.maxByOrNull { it.hourlyForecast.size }?.hourlyForecast ?: emptyList()
        val bestDaily = dataList.maxByOrNull { it.dailyForecast.size }?.dailyForecast ?: emptyList()

        val sunrise = dataList.flatMap { it.dailyForecast.take(1) }.firstNotNullOfOrNull { it.sunrise }
            ?: dataList.firstNotNullOfOrNull { it.sunrise } ?: ""
        val sunset = dataList.flatMap { it.dailyForecast.take(1) }.firstNotNullOfOrNull { it.sunset }
            ?: dataList.firstNotNullOfOrNull { it.sunset } ?: ""

        return WeatherReport(
            location = location,
            timestamp = System.currentTimeMillis(),
            currentTemp = avgTemp,
            feelsLike = avgFeelsLike,
            tempMin = tempMin,
            tempMax = tempMax,
            condition = condition,
            description = aiResponse?.summary ?: dataList.firstOrNull { it.description.isNotEmpty() }?.description ?: "",
            humidity = avgHumidity,
            pressure = avgPressure,
            windSpeed = avgWind,
            windDirection = windDir,
            visibility = avgVisibility,
            uvIndex = avgUv,
            cloudCover = avgCloud,
            dewPoint = dewPoint,
            sunrise = sunrise,
            sunset = sunset,
            hourlyForecast = bestHourly,
            dailyForecast = bestDaily,
            aiSummary = aiResponse?.summary ?: "",
            aiRecommendations = aiResponse?.recommendations ?: emptyList(),
            providerData = dataList,
            confidenceScore = aiResponse?.confidence ?: 0
        )
    }

    private fun mapStringCondition(condition: String): WeatherCondition = when (condition.lowercase()) {
        "clear" -> WeatherCondition.CLEAR_DAY
        "partly_cloudy" -> WeatherCondition.PARTLY_CLOUDY_DAY
        "cloudy" -> WeatherCondition.CLOUDY
        "rain" -> WeatherCondition.RAIN
        "heavy_rain" -> WeatherCondition.HEAVY_RAIN
        "drizzle" -> WeatherCondition.DRIZZLE
        "thunderstorm" -> WeatherCondition.THUNDERSTORM
        "snow" -> WeatherCondition.SNOW
        "fog" -> WeatherCondition.FOG
        "windy" -> WeatherCondition.WINDY
        else -> WeatherCondition.UNKNOWN
    }
}
