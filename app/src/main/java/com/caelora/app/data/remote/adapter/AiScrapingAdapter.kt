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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiScrapingAdapter @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) : WeatherProviderAdapter {

    override val providerId = "ai_scraping"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = (provider.requestTemplate ?: provider.baseUrl)
                    .replace("{lat}", ctx.lat.toString())
                    .replace("{lon}", ctx.lon.toString())
                    .replace("{city}", ctx.city)

                val response = client.newCall(
                    Request.Builder().url(url)
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                        .build()
                ).execute()
                if (!response.isSuccessful) return@withContext null
                val html = response.body?.string() ?: return@withContext null

                val doc = Jsoup.parse(html)
                doc.select("script, style, nav, footer, header, iframe, svg, noscript").remove()
                val textContent = doc.body()?.text()?.take(4000) ?: return@withContext null

                val aiResponse = callAiForParsing(ctx, textContent, provider.displayName)
                aiResponse
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    private fun callAiForParsing(
        ctx: ProviderRequestContext,
        pageText: String,
        siteName: String
    ): WeatherData? {
        return try {
            val prompt = buildString {
                appendLine("Extract weather data from this webpage text for location: ${ctx.city} (${ctx.lat}, ${ctx.lon})")
                appendLine("Website: $siteName")
                appendLine()
                appendLine("PAGE CONTENT:")
                appendLine(pageText)
                appendLine()
                appendLine("Extract and respond ONLY with valid JSON:")
                appendLine("""{
  "temperature": <current temp in Celsius as number or null>,
  "feels_like": <feels like in Celsius as number or null>,
  "temp_min": <min temp as number or null>,
  "temp_max": <max temp as number or null>,
  "humidity": <humidity percentage as integer or null>,
  "wind_speed": <wind speed in m/s as number or null>,
  "wind_direction": <wind direction in degrees as integer or null>,
  "pressure": <pressure in hPa as number or null>,
  "visibility": <visibility in km as number or null>,
  "uv_index": <UV index as number or null>,
  "cloud_cover": <cloud cover percentage as integer or null>,
  "condition": "<one of: clear_day, clear_night, partly_cloudy_day, cloudy, drizzle, light_rain, rain, heavy_rain, thunderstorm, light_snow, snow, heavy_snow, fog, windy, unknown>",
  "description": "<short weather description>",
  "hourly": [{"time": "HH:mm", "temp": <number>, "condition": "<condition>"}],
  "daily": [{"date": "YYYY-MM-DD", "temp_min": <number>, "temp_max": <number>, "condition": "<condition>"}]
}""")
            }

            val aiConfig = AiConfigHolder.currentConfig ?: return null
            val responseText = when {
                aiConfig.provider.baseUrl.contains("generativelanguage") -> {
                    callGeminiDirect(aiConfig, prompt)
                }
                else -> {
                    callOpenAiDirect(aiConfig, prompt)
                }
            }
            if (responseText == null) return null

            parseAiWeatherResponse(responseText, siteName)
        } catch (e: Exception) {
            null
        }
    }

    private fun callOpenAiDirect(
        aiConfig: com.caelora.app.data.model.AiConfig,
        prompt: String
    ): String? {
        val requestBody = """{"model":"${aiConfig.model}","messages":[{"role":"user","content":${json.encodeToString(kotlinx.serialization.serializer<String>(), prompt)}}],"temperature":0.1,"max_tokens":1500}"""
        val httpRequest = Request.Builder()
            .url("${aiConfig.provider.baseUrl}chat/completions")
            .header("Authorization", "Bearer ${aiConfig.apiKey}")
            .header("Content-Type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()
        val response = client.newCall(httpRequest).execute()
        if (!response.isSuccessful) return null
        val body = response.body?.string() ?: return null
        val root = json.parseToJsonElement(body).jsonObject
        return root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
    }

    private fun callGeminiDirect(
        aiConfig: com.caelora.app.data.model.AiConfig,
        prompt: String
    ): String? {
        val requestBody = """{"contents":[{"parts":[{"text":${json.encodeToString(kotlinx.serialization.serializer<String>(), prompt)}}]}]}"""
        val url = "${aiConfig.provider.baseUrl}models/${aiConfig.model}:generateContent?key=${aiConfig.apiKey}"
        val httpRequest = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()
        val response = client.newCall(httpRequest).execute()
        if (!response.isSuccessful) return null
        val body = response.body?.string() ?: return null
        val root = json.parseToJsonElement(body).jsonObject
        return root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject?.get("parts")?.jsonArray
            ?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.content
    }

    private fun parseAiWeatherResponse(responseText: String, siteName: String): WeatherData? {
        return try {
            val cleaned = responseText.replace("```json", "").replace("```", "").trim()
            val obj = json.parseToJsonElement(cleaned).jsonObject

            val hourly = obj["hourly"]?.jsonArray?.mapNotNull { hEl ->
                try {
                    val h = hEl.jsonObject
                    HourlyWeather(
                        time = h["time"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        temperature = h["temp"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                        condition = parseCondition(h["condition"]?.jsonPrimitive?.content ?: "unknown")
                    )
                } catch (e: Exception) { null }
            } ?: emptyList()

            val daily = obj["daily"]?.jsonArray?.mapNotNull { dEl ->
                try {
                    val d = dEl.jsonObject
                    DailyWeather(
                        date = d["date"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        tempMin = d["temp_min"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                        tempMax = d["temp_max"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                        condition = parseCondition(d["condition"]?.jsonPrimitive?.content ?: "unknown")
                    )
                } catch (e: Exception) { null }
            } ?: emptyList()

            WeatherData(
                providerName = siteName,
                temperature = obj["temperature"]?.jsonPrimitive?.doubleOrNull,
                feelsLike = obj["feels_like"]?.jsonPrimitive?.doubleOrNull,
                tempMin = obj["temp_min"]?.jsonPrimitive?.doubleOrNull,
                tempMax = obj["temp_max"]?.jsonPrimitive?.doubleOrNull,
                humidity = obj["humidity"]?.jsonPrimitive?.intOrNull,
                windSpeed = obj["wind_speed"]?.jsonPrimitive?.doubleOrNull,
                windDirection = obj["wind_direction"]?.jsonPrimitive?.intOrNull,
                pressure = obj["pressure"]?.jsonPrimitive?.doubleOrNull,
                visibility = obj["visibility"]?.jsonPrimitive?.doubleOrNull,
                uvIndex = obj["uv_index"]?.jsonPrimitive?.doubleOrNull,
                cloudCover = obj["cloud_cover"]?.jsonPrimitive?.intOrNull,
                condition = parseCondition(obj["condition"]?.jsonPrimitive?.content ?: "unknown"),
                description = obj["description"]?.jsonPrimitive?.content ?: "",
                hourlyForecast = hourly,
                dailyForecast = daily,
                fetchedAt = System.currentTimeMillis()
            )
        } catch (e: Exception) { null }
    }

    private fun parseCondition(c: String): WeatherCondition = when (c.lowercase()) {
        "clear_day" -> WeatherCondition.CLEAR_DAY
        "clear_night" -> WeatherCondition.CLEAR_NIGHT
        "partly_cloudy_day" -> WeatherCondition.PARTLY_CLOUDY_DAY
        "partly_cloudy_night" -> WeatherCondition.PARTLY_CLOUDY_NIGHT
        "cloudy" -> WeatherCondition.CLOUDY
        "drizzle" -> WeatherCondition.DRIZZLE
        "light_rain" -> WeatherCondition.LIGHT_RAIN
        "rain" -> WeatherCondition.RAIN
        "heavy_rain" -> WeatherCondition.HEAVY_RAIN
        "thunderstorm" -> WeatherCondition.THUNDERSTORM
        "light_snow" -> WeatherCondition.LIGHT_SNOW
        "snow" -> WeatherCondition.SNOW
        "heavy_snow" -> WeatherCondition.HEAVY_SNOW
        "fog" -> WeatherCondition.FOG
        "windy" -> WeatherCondition.WINDY
        else -> WeatherCondition.UNKNOWN
    }
}

object AiConfigHolder {
    var currentConfig: com.caelora.app.data.model.AiConfig? = null
}
