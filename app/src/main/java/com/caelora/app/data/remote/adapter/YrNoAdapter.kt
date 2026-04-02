package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import com.caelora.app.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YrNoAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "yr_no"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=${ctx.lat}&lon=${ctx.lon}"
                val response = client.newCall(
                    Request.Builder().url(url)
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
                val symbolCode = next1h?.get("summary")?.jsonObject
                    ?.get("symbol_code")?.jsonPrimitive?.content ?: ""

                val hourlyList = timeseries.take(24).mapNotNull { ts ->
                    val obj = ts.jsonObject
                    val time = obj["time"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val det = obj["data"]?.jsonObject
                        ?.get("instant")?.jsonObject
                        ?.get("details")?.jsonObject ?: return@mapNotNull null
                    val nh = obj["data"]?.jsonObject?.get("next_1_hours")?.jsonObject
                    HourlyWeather(
                        time = time,
                        temperature = det["air_temperature"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        condition = mapYrSymbol(
                            nh?.get("summary")?.jsonObject
                                ?.get("symbol_code")?.jsonPrimitive?.content ?: ""
                        ),
                        humidity = det["relative_humidity"]?.jsonPrimitive?.doubleOrNull?.toInt(),
                        windSpeed = det["wind_speed"]?.jsonPrimitive?.doubleOrNull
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
            } catch (e: Exception) { null }
        }

    companion object {
        fun mapYrSymbol(symbol: String): WeatherCondition {
            val base = symbol.replace("_night", "").replace("_day", "")
            return when {
                base == "clearsky" -> if ("night" in symbol) WeatherCondition.CLEAR_NIGHT else WeatherCondition.CLEAR_DAY
                base == "fair" || base == "partlycloudy" ->
                    if ("night" in symbol) WeatherCondition.PARTLY_CLOUDY_NIGHT else WeatherCondition.PARTLY_CLOUDY_DAY
                base == "cloudy" -> WeatherCondition.CLOUDY
                "fog" in base -> WeatherCondition.FOG
                "heavyrain" in base -> WeatherCondition.HEAVY_RAIN
                "lightrain" in base || "drizzle" in base -> WeatherCondition.LIGHT_RAIN
                "rain" in base -> WeatherCondition.RAIN
                "sleet" in base -> WeatherCondition.SLEET
                "heavysnow" in base -> WeatherCondition.HEAVY_SNOW
                "lightsnow" in base -> WeatherCondition.LIGHT_SNOW
                "snow" in base -> WeatherCondition.SNOW
                "thunder" in base -> WeatherCondition.THUNDERSTORM
                else -> WeatherCondition.UNKNOWN
            }
        }
    }
}
