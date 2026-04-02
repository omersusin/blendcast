package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.DailyWeather
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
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
class OpenMeteoAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "open_meteo"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.open-meteo.com/v1/forecast?" +
                    "latitude=${ctx.lat}&longitude=${ctx.lon}" +
                    "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code," +
                    "wind_speed_10m,wind_direction_10m,surface_pressure,cloud_cover,uv_index,dew_point_2m" +
                    "&hourly=temperature_2m,weather_code,precipitation_probability,relative_humidity_2m,wind_speed_10m" +
                    "&daily=temperature_2m_max,temperature_2m_min,weather_code,precipitation_probability_max,sunrise,sunset" +
                    "&timezone=auto&forecast_days=${ctx.days}"

                val body = executeGet(url) ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject
                val current = root["current"]?.jsonObject ?: return@withContext null

                WeatherData(
                    providerName = "Open-Meteo",
                    temperature = current["temperature_2m"]?.jsonPrimitive?.doubleOrNull,
                    humidity = current["relative_humidity_2m"]?.jsonPrimitive?.intOrNull,
                    feelsLike = current["apparent_temperature"]?.jsonPrimitive?.doubleOrNull,
                    windSpeed = current["wind_speed_10m"]?.jsonPrimitive?.doubleOrNull,
                    windDirection = current["wind_direction_10m"]?.jsonPrimitive?.intOrNull,
                    pressure = current["surface_pressure"]?.jsonPrimitive?.doubleOrNull,
                    cloudCover = current["cloud_cover"]?.jsonPrimitive?.intOrNull,
                    uvIndex = current["uv_index"]?.jsonPrimitive?.doubleOrNull,
                    dewPoint = current["dew_point_2m"]?.jsonPrimitive?.doubleOrNull,
                    condition = mapWmoCode(current["weather_code"]?.jsonPrimitive?.intOrNull ?: 0),
                    hourlyForecast = parseHourly(root["hourly"]?.jsonObject),
                    dailyForecast = parseDaily(root["daily"]?.jsonObject),
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }

    private fun executeGet(url: String): String? {
        val response = client.newCall(Request.Builder().url(url).build()).execute()
        return if (response.isSuccessful) response.body?.string() else null
    }

    private fun parseHourly(hourly: JsonObject?): List<HourlyWeather> {
        if (hourly == null) return emptyList()
        val times = hourly["time"]?.jsonArray ?: return emptyList()
        val temps = hourly["temperature_2m"]?.jsonArray ?: return emptyList()
        val codes = hourly["weather_code"]?.jsonArray
        val precip = hourly["precipitation_probability"]?.jsonArray
        val humidity = hourly["relative_humidity_2m"]?.jsonArray
        val wind = hourly["wind_speed_10m"]?.jsonArray

        return times.take(24).mapIndexed { i, t ->
            HourlyWeather(
                time = t.jsonPrimitive.content,
                temperature = temps.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                condition = mapWmoCode(codes?.getOrNull(i)?.jsonPrimitive?.intOrNull ?: 0),
                precipitationProbability = precip?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                humidity = humidity?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                windSpeed = wind?.getOrNull(i)?.jsonPrimitive?.doubleOrNull
            )
        }
    }

    private fun parseDaily(daily: JsonObject?): List<DailyWeather> {
        if (daily == null) return emptyList()
        val dates = daily["time"]?.jsonArray ?: return emptyList()
        val maxT = daily["temperature_2m_max"]?.jsonArray ?: return emptyList()
        val minT = daily["temperature_2m_min"]?.jsonArray ?: return emptyList()
        val codes = daily["weather_code"]?.jsonArray
        val precip = daily["precipitation_probability_max"]?.jsonArray
        val sunrises = daily["sunrise"]?.jsonArray
        val sunsets = daily["sunset"]?.jsonArray

        return dates.mapIndexed { i, d ->
            DailyWeather(
                date = d.jsonPrimitive.content,
                tempMax = maxT.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                tempMin = minT.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                condition = mapWmoCode(codes?.getOrNull(i)?.jsonPrimitive?.intOrNull ?: 0),
                precipitationProbability = precip?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                sunrise = sunrises?.getOrNull(i)?.jsonPrimitive?.content,
                sunset = sunsets?.getOrNull(i)?.jsonPrimitive?.content
            )
        }
    }

    companion object {
        fun mapWmoCode(code: Int): WeatherCondition = when (code) {
            0 -> WeatherCondition.CLEAR_DAY
            1, 2 -> WeatherCondition.PARTLY_CLOUDY_DAY
            3 -> WeatherCondition.OVERCAST
            45, 48 -> WeatherCondition.FOG
            51, 53 -> WeatherCondition.DRIZZLE
            55, 61 -> WeatherCondition.LIGHT_RAIN
            56, 57, 66, 67 -> WeatherCondition.SLEET
            63 -> WeatherCondition.RAIN
            65, 82 -> WeatherCondition.HEAVY_RAIN
            71 -> WeatherCondition.LIGHT_SNOW
            73 -> WeatherCondition.SNOW
            75, 77, 86 -> WeatherCondition.HEAVY_SNOW
            80, 81 -> WeatherCondition.RAIN
            85 -> WeatherCondition.SNOW
            95, 96, 99 -> WeatherCondition.THUNDERSTORM
            else -> WeatherCondition.UNKNOWN
        }
    }
}
