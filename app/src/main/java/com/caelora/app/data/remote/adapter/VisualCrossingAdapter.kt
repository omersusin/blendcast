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
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VisualCrossingAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "visual_crossing"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            val key = ctx.apiKey ?: provider.apiKey
            if (key.isBlank()) return@withContext null
            try {
                val url = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline" +
                    "/${ctx.lat},${ctx.lon}?unitGroup=metric&key=$key&contentType=json&include=current,hours,days"
                val response = client.newCall(Request.Builder().url(url).build()).execute()
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val current = root["currentConditions"]?.jsonObject

                val dailyList = root["days"]?.jsonArray?.take(ctx.days)?.map { dEl ->
                    val d = dEl.jsonObject
                    DailyWeather(
                        date = d["datetime"]?.jsonPrimitive?.content ?: "",
                        tempMax = d["tempmax"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        tempMin = d["tempmin"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapIcon(d["icon"]?.jsonPrimitive?.content ?: ""),
                        precipitationProbability = d["precipprob"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                        sunrise = d["sunrise"]?.jsonPrimitive?.content,
                        sunset = d["sunset"]?.jsonPrimitive?.content,
                        description = d["conditions"]?.jsonPrimitive?.content ?: ""
                    )
                } ?: emptyList()

                val hourlyList = root["days"]?.jsonArray?.firstOrNull()?.jsonObject
                    ?.get("hours")?.jsonArray?.map { hEl ->
                        val h = hEl.jsonObject
                        HourlyWeather(
                            time = h["datetime"]?.jsonPrimitive?.content ?: "",
                            temperature = h["temp"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            condition = mapIcon(h["icon"]?.jsonPrimitive?.content ?: ""),
                            precipitationProbability = h["precipprob"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                            humidity = h["humidity"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                            windSpeed = h["windspeed"]?.jsonPrimitive?.doubleOrNull?.let { it / 3.6 }
                        )
                    } ?: emptyList()

                WeatherData(
                    providerName = "Visual Crossing",
                    temperature = current?.get("temp")?.jsonPrimitive?.doubleOrNull,
                    feelsLike = current?.get("feelslike")?.jsonPrimitive?.doubleOrNull,
                    humidity = current?.get("humidity")?.jsonPrimitive?.doubleOrNull?.toInt(),
                    windSpeed = current?.get("windspeed")?.jsonPrimitive?.doubleOrNull?.let { it / 3.6 },
                    windDirection = current?.get("winddir")?.jsonPrimitive?.doubleOrNull?.toInt(),
                    pressure = current?.get("pressure")?.jsonPrimitive?.doubleOrNull,
                    visibility = current?.get("visibility")?.jsonPrimitive?.doubleOrNull,
                    cloudCover = current?.get("cloudcover")?.jsonPrimitive?.doubleOrNull?.toInt(),
                    uvIndex = current?.get("uvindex")?.jsonPrimitive?.doubleOrNull,
                    dewPoint = current?.get("dew")?.jsonPrimitive?.doubleOrNull,
                    description = current?.get("conditions")?.jsonPrimitive?.content ?: "",
                    condition = mapIcon(current?.get("icon")?.jsonPrimitive?.content ?: ""),
                    hourlyForecast = hourlyList,
                    dailyForecast = dailyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }

    private fun mapIcon(icon: String): WeatherCondition = when (icon) {
        "clear-day" -> WeatherCondition.CLEAR_DAY
        "clear-night" -> WeatherCondition.CLEAR_NIGHT
        "partly-cloudy-day" -> WeatherCondition.PARTLY_CLOUDY_DAY
        "partly-cloudy-night" -> WeatherCondition.PARTLY_CLOUDY_NIGHT
        "cloudy" -> WeatherCondition.CLOUDY
        "rain" -> WeatherCondition.RAIN
        "showers-day", "showers-night" -> WeatherCondition.LIGHT_RAIN
        "snow" -> WeatherCondition.SNOW
        "thunder-rain", "thunder-showers-day", "thunder-showers-night" -> WeatherCondition.THUNDERSTORM
        "fog" -> WeatherCondition.FOG
        "wind" -> WeatherCondition.WINDY
        "hail", "sleet" -> WeatherCondition.SLEET
        else -> WeatherCondition.UNKNOWN
    }
}
