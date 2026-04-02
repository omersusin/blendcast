package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.DailyWeather
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenWeatherAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "openweather_onecall"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            val key = ctx.apiKey ?: provider.apiKey
            if (key.isBlank()) return@withContext null
            try {
                val url = "https://api.openweathermap.org/data/3.0/onecall" +
                    "?lat=${ctx.lat}&lon=${ctx.lon}&appid=$key&units=metric&lang=${ctx.lang}"
                val response = client.newCall(Request.Builder().url(url).build()).execute()
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val current = root["current"]?.jsonObject ?: return@withContext null
                val weather = current["weather"]?.jsonArray?.firstOrNull()?.jsonObject

                val hourlyList = root["hourly"]?.jsonArray?.take(24)?.map { hEl ->
                    val h = hEl.jsonObject
                    val w = h["weather"]?.jsonArray?.firstOrNull()?.jsonObject
                    HourlyWeather(
                        time = (h["dt"]?.jsonPrimitive?.longOrNull ?: 0).let {
                            java.time.Instant.ofEpochSecond(it).toString()
                        },
                        temperature = h["temp"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapOwmId(w?.get("id")?.jsonPrimitive?.intOrNull ?: 0),
                        precipitationProbability = h["pop"]?.jsonPrimitive?.doubleOrNull?.let { (it * 100).toInt() },
                        humidity = h["humidity"]?.jsonPrimitive?.intOrNull,
                        windSpeed = h["wind_speed"]?.jsonPrimitive?.doubleOrNull
                    )
                } ?: emptyList()

                val dailyList = root["daily"]?.jsonArray?.map { dEl ->
                    val d = dEl.jsonObject
                    val temp = d["temp"]?.jsonObject
                    val w = d["weather"]?.jsonArray?.firstOrNull()?.jsonObject
                    DailyWeather(
                        date = (d["dt"]?.jsonPrimitive?.longOrNull ?: 0).let {
                            java.time.Instant.ofEpochSecond(it).atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate().toString()
                        },
                        tempMax = temp?.get("max")?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        tempMin = temp?.get("min")?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapOwmId(w?.get("id")?.jsonPrimitive?.intOrNull ?: 0),
                        precipitationProbability = d["pop"]?.jsonPrimitive?.doubleOrNull?.let { (it * 100).toInt() },
                        sunrise = (d["sunrise"]?.jsonPrimitive?.longOrNull ?: 0).let {
                            java.time.Instant.ofEpochSecond(it).toString()
                        },
                        sunset = (d["sunset"]?.jsonPrimitive?.longOrNull ?: 0).let {
                            java.time.Instant.ofEpochSecond(it).toString()
                        },
                        description = w?.get("description")?.jsonPrimitive?.content ?: ""
                    )
                } ?: emptyList()

                WeatherData(
                    providerName = "OpenWeather",
                    temperature = current["temp"]?.jsonPrimitive?.doubleOrNull,
                    feelsLike = current["feels_like"]?.jsonPrimitive?.doubleOrNull,
                    humidity = current["humidity"]?.jsonPrimitive?.intOrNull,
                    windSpeed = current["wind_speed"]?.jsonPrimitive?.doubleOrNull,
                    windDirection = current["wind_deg"]?.jsonPrimitive?.intOrNull,
                    pressure = current["pressure"]?.jsonPrimitive?.doubleOrNull,
                    visibility = current["visibility"]?.jsonPrimitive?.doubleOrNull?.let { it / 1000 },
                    cloudCover = current["clouds"]?.jsonPrimitive?.intOrNull,
                    uvIndex = current["uvi"]?.jsonPrimitive?.doubleOrNull,
                    dewPoint = current["dew_point"]?.jsonPrimitive?.doubleOrNull,
                    description = weather?.get("description")?.jsonPrimitive?.content ?: "",
                    condition = mapOwmId(weather?.get("id")?.jsonPrimitive?.intOrNull ?: 0),
                    hourlyForecast = hourlyList,
                    dailyForecast = dailyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }

    private fun mapOwmId(id: Int): WeatherCondition = when {
        id == 800 -> WeatherCondition.CLEAR_DAY
        id == 801 -> WeatherCondition.PARTLY_CLOUDY_DAY
        id in 802..804 -> WeatherCondition.CLOUDY
        id in 200..232 -> WeatherCondition.THUNDERSTORM
        id in 300..321 -> WeatherCondition.DRIZZLE
        id in 500..501 -> WeatherCondition.LIGHT_RAIN
        id == 502 || id == 503 -> WeatherCondition.RAIN
        id in 504..531 -> WeatherCondition.HEAVY_RAIN
        id in 600..601 -> WeatherCondition.LIGHT_SNOW
        id == 602 -> WeatherCondition.HEAVY_SNOW
        id in 611..616 -> WeatherCondition.SLEET
        id in 620..622 -> WeatherCondition.SNOW
        id == 701 || id == 741 -> WeatherCondition.FOG
        id == 711 || id == 721 -> WeatherCondition.HAZE
        id == 731 || id == 751 || id == 761 || id == 762 -> WeatherCondition.HAZE
        id == 771 || id == 781 -> WeatherCondition.WINDY
        else -> WeatherCondition.UNKNOWN
    }
}
