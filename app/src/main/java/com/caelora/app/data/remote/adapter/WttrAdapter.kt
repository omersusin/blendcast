package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.DailyWeather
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
class WttrAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "wttr_in"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val city = ctx.city.ifEmpty { "${ctx.lat},${ctx.lon}" }
                val url = "https://wttr.in/$city?format=j1"
                val response = client.newCall(Request.Builder().url(url).build()).execute()
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val root = json.parseToJsonElement(body).jsonObject

                val current = root["current_condition"]?.jsonArray
                    ?.firstOrNull()?.jsonObject ?: return@withContext null

                val dailyList = root["weather"]?.jsonArray?.mapNotNull { dayEl ->
                    val day = dayEl.jsonObject
                    DailyWeather(
                        date = day["date"]?.jsonPrimitive?.content ?: "",
                        tempMax = day["maxtempC"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
                        tempMin = day["mintempC"]?.jsonPrimitive?.doubleOrNull ?: 0.0,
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
            } catch (e: Exception) { null }
        }
}
