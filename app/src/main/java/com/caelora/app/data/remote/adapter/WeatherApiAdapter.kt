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
class WeatherApiAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "weatherapi"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            val key = ctx.apiKey ?: provider.apiKey
            if (key.isBlank()) return@withContext null
            try {
                val url = "https://api.weatherapi.com/v1/forecast.json" +
                    "?key=$key&q=${ctx.lat},${ctx.lon}&days=${ctx.days}&aqi=no&alerts=no"
                val response = client.newCall(Request.Builder().url(url).build()).execute()
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val current = root["current"]?.jsonObject ?: return@withContext null
                val forecast = root["forecast"]?.jsonObject

                val hourlyList = forecast?.get("forecastday")?.jsonArray
                    ?.firstOrNull()?.jsonObject
                    ?.get("hour")?.jsonArray?.map { hEl ->
                        val h = hEl.jsonObject
                        HourlyWeather(
                            time = h["time"]?.jsonPrimitive?.content ?: "",
                            temperature = h["temp_c"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                            condition = mapCode(h["condition"]?.jsonObject?.get("code")?.jsonPrimitive?.intOrNull ?: 0),
                            precipitationProbability = h["chance_of_rain"]?.jsonPrimitive?.intOrNull,
                            humidity = h["humidity"]?.jsonPrimitive?.intOrNull,
                            windSpeed = h["wind_kph"]?.jsonPrimitive?.doubleOrNull?.let { it / 3.6 }
                        )
                    } ?: emptyList()

                val dailyList = forecast?.get("forecastday")?.jsonArray?.map { dEl ->
                    val d = dEl.jsonObject
                    val day = d["day"]?.jsonObject
                    val astro = d["astro"]?.jsonObject
                    DailyWeather(
                        date = d["date"]?.jsonPrimitive?.content ?: "",
                        tempMax = day?.get("maxtemp_c")?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        tempMin = day?.get("mintemp_c")?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapCode(day?.get("condition")?.jsonObject?.get("code")?.jsonPrimitive?.intOrNull ?: 0),
                        precipitationProbability = day?.get("daily_chance_of_rain")?.jsonPrimitive?.intOrNull,
                        sunrise = astro?.get("sunrise")?.jsonPrimitive?.content,
                        sunset = astro?.get("sunset")?.jsonPrimitive?.content,
                        description = day?.get("condition")?.jsonObject?.get("text")?.jsonPrimitive?.content ?: ""
                    )
                } ?: emptyList()

                WeatherData(
                    providerName = "WeatherAPI",
                    temperature = current["temp_c"]?.jsonPrimitive?.doubleOrNull,
                    feelsLike = current["feelslike_c"]?.jsonPrimitive?.doubleOrNull,
                    humidity = current["humidity"]?.jsonPrimitive?.intOrNull,
                    windSpeed = current["wind_kph"]?.jsonPrimitive?.doubleOrNull?.let { it / 3.6 },
                    windDirection = current["wind_degree"]?.jsonPrimitive?.intOrNull,
                    pressure = current["pressure_mb"]?.jsonPrimitive?.doubleOrNull,
                    visibility = current["vis_km"]?.jsonPrimitive?.doubleOrNull,
                    cloudCover = current["cloud"]?.jsonPrimitive?.intOrNull,
                    uvIndex = current["uv"]?.jsonPrimitive?.doubleOrNull,
                    description = current["condition"]?.jsonObject?.get("text")?.jsonPrimitive?.content ?: "",
                    condition = mapCode(current["condition"]?.jsonObject?.get("code")?.jsonPrimitive?.intOrNull ?: 0),
                    hourlyForecast = hourlyList,
                    dailyForecast = dailyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }

    private fun mapCode(code: Int): WeatherCondition = when (code) {
        1000 -> WeatherCondition.CLEAR_DAY
        1003 -> WeatherCondition.PARTLY_CLOUDY_DAY
        1006, 1009 -> WeatherCondition.CLOUDY
        1030, 1135, 1147 -> WeatherCondition.FOG
        1063, 1150, 1153, 1180 -> WeatherCondition.LIGHT_RAIN
        1066, 1210, 1213 -> WeatherCondition.LIGHT_SNOW
        1069, 1204, 1207, 1249, 1252 -> WeatherCondition.SLEET
        1087, 1273, 1276 -> WeatherCondition.THUNDERSTORM
        1183, 1186, 1189, 1240 -> WeatherCondition.RAIN
        1192, 1195, 1243, 1246 -> WeatherCondition.HEAVY_RAIN
        1114, 1216, 1219, 1255, 1279 -> WeatherCondition.SNOW
        1117, 1222, 1225, 1258, 1282 -> WeatherCondition.HEAVY_SNOW
        else -> WeatherCondition.UNKNOWN
    }
}
