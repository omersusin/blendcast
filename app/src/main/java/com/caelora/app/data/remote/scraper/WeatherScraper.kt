package com.caelora.app.data.remote.scraper

import com.caelora.app.data.model.DailyWeather
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import com.caelora.app.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherScraper @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun fetchOpenMeteo(lat: Double, lon: Double): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = Constants.OPEN_METEO_URL
                    .replace("{lat}", lat.toString())
                    .replace("{lon}", lon.toString())

                val response = client.newCall(
                    Request.Builder().url(url).build()
                ).execute()

                if (!response.isSuccessful) return@withContext null

                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val current = root["current"]?.jsonObject ?: return@withContext null
                val hourly = root["hourly"]?.jsonObject
                val daily = root["daily"]?.jsonObject

                val hourlyList = parseOpenMeteoHourly(hourly)
                val dailyList = parseOpenMeteoDaily(daily)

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
                    condition = mapWmoCode(
                        current["weather_code"]?.jsonPrimitive?.intOrNull ?: 0
                    ),
                    hourlyForecast = hourlyList,
                    dailyForecast = dailyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    suspend fun fetchWttr(cityName: String): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = Constants.WTTR_URL.replace("{city}", cityName)
                val response = client.newCall(
                    Request.Builder().url(url).build()
                ).execute()

                if (!response.isSuccessful) return@withContext null

                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val currentArr = root["current_condition"]?.jsonArray
                val current = currentArr?.firstOrNull()?.jsonObject ?: return@withContext null

                val weatherArr = root["weather"]?.jsonArray
                val dailyList = weatherArr?.mapNotNull { dayElement ->
                    val day = dayElement.jsonObject
                    val hourlyArr = day["hourly"]?.jsonArray
                    val maxTemp = day["maxtempC"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val minTemp = day["mintempC"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val date = day["date"]?.jsonPrimitive?.content ?: ""

                    DailyWeather(
                        date = date,
                        tempMax = maxTemp,
                        tempMin = minTemp,
                        condition = WeatherCondition.UNKNOWN
                    )
                } ?: emptyList()

                WeatherData(
                    providerName = "wttr.in",
                    temperature = current["temp_C"]?.jsonPrimitive?.doubleOrNull,
                    feelsLike = current["FeelsLikeC"]?.jsonPrimitive?.doubleOrNull,
                    humidity = current["humidity"]?.jsonPrimitive?.intOrNull,
                    windSpeed = current["windspeedKmph"]?.jsonPrimitive?.doubleOrNull?.let { it / 3.6 },
                    windDirection = current["winddirDegree"]?.jsonPrimitive?.intOrNull,
                    pressure = current["pressure"]?.jsonPrimitive?.doubleOrNull,
                    visibility = current["visibility"]?.jsonPrimitive?.doubleOrNull,
                    cloudCover = current["cloudcover"]?.jsonPrimitive?.intOrNull,
                    uvIndex = current["uvIndex"]?.jsonPrimitive?.doubleOrNull,
                    description = current["weatherDesc"]?.jsonArray
                        ?.firstOrNull()?.jsonObject
                        ?.get("value")?.jsonPrimitive?.content ?: "",
                    condition = WeatherCondition.UNKNOWN,
                    dailyForecast = dailyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    suspend fun fetchYrNo(lat: Double, lon: Double): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = Constants.YR_NO_URL
                    .replace("{lat}", lat.toString())
                    .replace("{lon}", lon.toString())

                val response = client.newCall(
                    Request.Builder()
                        .url(url)
                        .header("User-Agent", Constants.YR_NO_USER_AGENT)
                        .build()
                ).execute()

                if (!response.isSuccessful) return@withContext null

                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val timeseries = root["properties"]?.jsonObject
                    ?.get("timeseries")?.jsonArray ?: return@withContext null

                val first = timeseries.firstOrNull()?.jsonObject ?: return@withContext null
                val instant = first["data"]?.jsonObject
                    ?.get("instant")?.jsonObject
                    ?.get("details")?.jsonObject ?: return@withContext null

                val next1h = first["data"]?.jsonObject
                    ?.get("next_1_hours")?.jsonObject
                    ?.get("summary")?.jsonObject

                val symbolCode = next1h?.get("symbol_code")?.jsonPrimitive?.content ?: ""

                val hourlyList = timeseries.take(24).mapNotNull { ts ->
                    val obj = ts.jsonObject
                    val time = obj["time"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val details = obj["data"]?.jsonObject
                        ?.get("instant")?.jsonObject
                        ?.get("details")?.jsonObject ?: return@mapNotNull null

                    val nextHour = obj["data"]?.jsonObject
                        ?.get("next_1_hours")?.jsonObject

                    val prob = nextHour?.get("details")?.jsonObject
                        ?.get("precipitation_amount")?.jsonPrimitive?.doubleOrNull

                    HourlyWeather(
                        time = time,
                        temperature = details["air_temperature"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapYrSymbol(
                            nextHour?.get("summary")?.jsonObject
                                ?.get("symbol_code")?.jsonPrimitive?.content ?: ""
                        ),
                        humidity = details["relative_humidity"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                        windSpeed = details["wind_speed"]?.jsonPrimitive?.doubleOrNull
                    )
                }

                WeatherData(
                    providerName = "Yr.no",
                    temperature = instant["air_temperature"]?.jsonPrimitive?.doubleOrNull,
                    humidity = instant["relative_humidity"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                    pressure = instant["air_pressure_at_sea_level"]?.jsonPrimitive?.doubleOrNull,
                    windSpeed = instant["wind_speed"]?.jsonPrimitive?.doubleOrNull,
                    windDirection = instant["wind_from_direction"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                    windGust = instant["wind_speed_of_gust"]?.jsonPrimitive?.doubleOrNull,
                    cloudCover = instant["cloud_area_fraction"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                    dewPoint = instant["dew_point_temperature"]?.jsonPrimitive?.doubleOrNull,
                    uvIndex = instant["ultraviolet_index_clear_sky"]?.jsonPrimitive?.doubleOrNull,
                    condition = mapYrSymbol(symbolCode),
                    hourlyForecast = hourlyList,
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    suspend fun fetchFromCustomUrl(name: String, url: String, lat: Double, lon: Double, city: String): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val resolvedUrl = url
                    .replace("{lat}", lat.toString())
                    .replace("{lon}", lon.toString())
                    .replace("{city}", city)

                val response = client.newCall(
                    Request.Builder().url(resolvedUrl).build()
                ).execute()

                if (!response.isSuccessful) return@withContext null

                val body = response.body?.string() ?: return@withContext null

                WeatherData(
                    providerName = name,
                    description = body.take(2000),
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    private fun parseOpenMeteoHourly(hourly: JsonObject?): List<HourlyWeather> {
        if (hourly == null) return emptyList()
        val times = hourly["time"]?.jsonArray ?: return emptyList()
        val temps = hourly["temperature_2m"]?.jsonArray ?: return emptyList()
        val codes = hourly["weather_code"]?.jsonArray
        val precip = hourly["precipitation_probability"]?.jsonArray
        val humidity = hourly["relative_humidity_2m"]?.jsonArray
        val wind = hourly["wind_speed_10m"]?.jsonArray

        return times.take(24).mapIndexed { i, timeEl ->
            HourlyWeather(
                time = timeEl.jsonPrimitive.content,
                temperature = temps.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                condition = mapWmoCode(codes?.getOrNull(i)?.jsonPrimitive?.intOrNull ?: 0),
                precipitationProbability = precip?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                humidity = humidity?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                windSpeed = wind?.getOrNull(i)?.jsonPrimitive?.doubleOrNull
            )
        }
    }

    private fun parseOpenMeteoDaily(daily: JsonObject?): List<DailyWeather> {
        if (daily == null) return emptyList()
        val dates = daily["time"]?.jsonArray ?: return emptyList()
        val maxTemps = daily["temperature_2m_max"]?.jsonArray ?: return emptyList()
        val minTemps = daily["temperature_2m_min"]?.jsonArray ?: return emptyList()
        val codes = daily["weather_code"]?.jsonArray
        val precip = daily["precipitation_probability_max"]?.jsonArray
        val sunrises = daily["sunrise"]?.jsonArray
        val sunsets = daily["sunset"]?.jsonArray

        return dates.mapIndexed { i, dateEl ->
            DailyWeather(
                date = dateEl.jsonPrimitive.content,
                tempMax = maxTemps.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                tempMin = minTemps.getOrNull(i)?.jsonPrimitive?.doubleOrNull ?: 0.0,
                condition = mapWmoCode(codes?.getOrNull(i)?.jsonPrimitive?.intOrNull ?: 0),
                precipitationProbability = precip?.getOrNull(i)?.jsonPrimitive?.intOrNull,
                sunrise = sunrises?.getOrNull(i)?.jsonPrimitive?.content,
                sunset = sunsets?.getOrNull(i)?.jsonPrimitive?.content
            )
        }
    }

    private fun mapWmoCode(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition.CLEAR_DAY
        1, 2 -> WeatherCondition.PARTLY_CLOUDY_DAY
        3 -> WeatherCondition.OVERCAST
        45, 48 -> WeatherCondition.FOG
        51, 53 -> WeatherCondition.DRIZZLE
        55 -> WeatherCondition.LIGHT_RAIN
        56, 57 -> WeatherCondition.SLEET
        61 -> WeatherCondition.LIGHT_RAIN
        63 -> WeatherCondition.RAIN
        65 -> WeatherCondition.HEAVY_RAIN
        66, 67 -> WeatherCondition.SLEET
        71 -> WeatherCondition.LIGHT_SNOW
        73 -> WeatherCondition.SNOW
        75, 77 -> WeatherCondition.HEAVY_SNOW
        80, 81 -> WeatherCondition.RAIN
        82 -> WeatherCondition.HEAVY_RAIN
        85 -> WeatherCondition.SNOW
        86 -> WeatherCondition.HEAVY_SNOW
        95 -> WeatherCondition.THUNDERSTORM
        96, 99 -> WeatherCondition.THUNDERSTORM
        else -> WeatherCondition.UNKNOWN
    }

    private fun mapYrSymbol(symbol: String): WeatherCondition {
        val base = symbol.replace("_night", "").replace("_day", "")
        return when {
            base == "clearsky" -> if (symbol.contains("night")) WeatherCondition.CLEAR_NIGHT else WeatherCondition.CLEAR_DAY
            base == "fair" || base == "partlycloudy" ->
                if (symbol.contains("night")) WeatherCondition.PARTLY_CLOUDY_NIGHT
                else WeatherCondition.PARTLY_CLOUDY_DAY
            base == "cloudy" -> WeatherCondition.CLOUDY
            base.contains("fog") -> WeatherCondition.FOG
            base.contains("heavyrain") || base.contains("heavysleet") -> WeatherCondition.HEAVY_RAIN
            base.contains("lightrain") || base.contains("drizzle") -> WeatherCondition.LIGHT_RAIN
            base.contains("rain") -> WeatherCondition.RAIN
            base.contains("sleet") -> WeatherCondition.SLEET
            base.contains("heavysnow") -> WeatherCondition.HEAVY_SNOW
            base.contains("lightsnow") -> WeatherCondition.LIGHT_SNOW
            base.contains("snow") -> WeatherCondition.SNOW
            base.contains("thunder") -> WeatherCondition.THUNDERSTORM
            else -> WeatherCondition.UNKNOWN
        }
    }
}
