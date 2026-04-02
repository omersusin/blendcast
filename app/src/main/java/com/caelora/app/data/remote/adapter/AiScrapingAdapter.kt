package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.DailyWeather
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import com.caelora.app.data.remote.ai.AiResponseParser
import com.caelora.app.data.remote.ai.AiResponseParser.doubleField
import com.caelora.app.data.remote.ai.AiResponseParser.intField
import com.caelora.app.data.remote.ai.AiResponseParser.stringField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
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

                val textContent = extractWeatherContent(html)
                if (textContent.length < 30) return@withContext null

                val aiConfig = AiConfigHolder.currentConfig ?: return@withContext null
                val aiResponse = callAiForParsing(aiConfig, textContent, provider.displayName, ctx)
                aiResponse
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

    private fun extractWeatherContent(html: String): String {
        val doc = Jsoup.parse(html)

        val removeSelectors = listOf(
            "script", "style", "noscript", "iframe", "svg",
            "nav", "footer", "header",
            "[role=navigation]", "[role=banner]", "[role=contentinfo]",
            ".cookie-banner", ".ad", ".advertisement", ".social-share",
            ".sidebar", ".menu", ".popup", ".modal"
        )
        removeSelectors.forEach { doc.select(it).remove() }

        val weatherSelectors = listOf(
            "[class*=weather]", "[class*=forecast]", "[class*=temperature]",
            "[class*=current]", "[class*=condition]", "[class*=meteo]",
            "[id*=weather]", "[id*=forecast]",
            "main", "article", "[role=main]"
        )

        val sb = StringBuilder()
        for (selector in weatherSelectors) {
            doc.select(selector).forEach { element ->
                element.select("table").forEach { table ->
                    val headers = table.select("th").map { it.text().trim() }
                    table.select("tr").forEach { row ->
                        val cells = row.select("td").map { it.text().trim() }
                        if (cells.isNotEmpty()) {
                            if (headers.size == cells.size) {
                                sb.appendLine(headers.zip(cells).joinToString(" | ") { "${it.first}: ${it.second}" })
                            } else {
                                sb.appendLine(cells.joinToString(" | "))
                            }
                        }
                    }
                    table.remove()
                }
                val text = element.text().trim()
                if (text.length > 20) sb.appendLine(text)
            }
            if (sb.length > 2000) break
        }

        if (sb.length < 100) {
            sb.clear()
            sb.append(doc.body()?.text()?.take(4000) ?: "")
        }

        return sb.toString().take(4000)
    }

    private fun callAiForParsing(
        aiConfig: AiConfig, pageText: String, siteName: String, ctx: ProviderRequestContext
    ): WeatherData? {
        val prompt = """Extract weather data from this webpage for ${ctx.city} (${ctx.lat}, ${ctx.lon}).
Source: $siteName

PAGE CONTENT:
$pageText

Output ONLY valid JSON:
{"temperature":NUMBER_OR_NULL,"feels_like":NUMBER_OR_NULL,"humidity":INT_OR_NULL,"wind_speed":NUMBER_OR_NULL,"wind_direction":INT_OR_NULL,"pressure":NUMBER_OR_NULL,"visibility":NUMBER_OR_NULL,"uv_index":NUMBER_OR_NULL,"cloud_cover":INT_OR_NULL,"condition":"clear_day|cloudy|rain|snow|fog|unknown","description":"short text"}"""

        val responseText = when (aiConfig.provider) {
            AiProvider.OPENROUTER, AiProvider.GROQ -> callOpenAi(aiConfig, prompt)
            AiProvider.GEMINI -> callGeminiDirect(aiConfig, prompt)
        } ?: return null

        return parseWeatherJson(responseText, siteName)
    }

    private fun callOpenAi(config: AiConfig, prompt: String): String? {
        val body = json.encodeToString(
            kotlinx.serialization.serializer<Map<String, Any>>(),
            mapOf(
                "model" to config.model,
                "messages" to listOf(mapOf("role" to "user", "content" to prompt)),
                "temperature" to 0.1,
                "max_tokens" to 600
            )
        ).toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("${config.provider.baseUrl}chat/completions")
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
            .apply {
                if (config.provider == AiProvider.OPENROUTER) {
                    header("HTTP-Referer", "https://github.com/omersusin/caelora")
                    header("X-Title", "Caelora Weather")
                }
            }
            .post(body)
            .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) return null
        val respBody = response.body?.string() ?: return null
        val root = json.parseToJsonElement(respBody).jsonObject
        return root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
    }

    private fun callGeminiDirect(config: AiConfig, prompt: String): String? {
        val body = """{"contents":[{"parts":[{"text":${json.encodeToString(kotlinx.serialization.serializer<String>(), prompt)}}]}]}"""
            .toRequestBody("application/json".toMediaType())

        val url = "${config.provider.baseUrl}models/${config.model}:generateContent?key=${config.apiKey}"
        val request = Request.Builder().url(url)
            .header("Content-Type", "application/json")
            .post(body).build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) return null
        val respBody = response.body?.string() ?: return null
        val root = json.parseToJsonElement(respBody).jsonObject
        return root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject?.get("parts")?.jsonArray
            ?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.content
    }

    private fun parseWeatherJson(responseText: String, siteName: String): WeatherData? {
        val jsonStr = AiResponseParser.extractJson(responseText) ?: return null
        return try {
            val obj = json.parseToJsonElement(jsonStr).jsonObject
            WeatherData(
                providerName = siteName,
                temperature = obj.doubleField("temperature"),
                feelsLike = obj.doubleField("feels_like"),
                humidity = obj.intField("humidity"),
                windSpeed = obj.doubleField("wind_speed"),
                windDirection = obj.intField("wind_direction"),
                pressure = obj.doubleField("pressure"),
                visibility = obj.doubleField("visibility"),
                uvIndex = obj.doubleField("uv_index"),
                cloudCover = obj.intField("cloud_cover"),
                condition = parseCondition(obj.stringField("condition") ?: "unknown"),
                description = obj.stringField("description") ?: "",
                fetchedAt = System.currentTimeMillis()
            )
        } catch (e: Exception) { null }
    }

    private fun parseCondition(c: String): WeatherCondition = when (c.lowercase()) {
        "clear_day" -> WeatherCondition.CLEAR_DAY
        "clear_night" -> WeatherCondition.CLEAR_NIGHT
        "partly_cloudy_day" -> WeatherCondition.PARTLY_CLOUDY_DAY
        "cloudy" -> WeatherCondition.CLOUDY
        "drizzle" -> WeatherCondition.DRIZZLE
        "light_rain" -> WeatherCondition.LIGHT_RAIN
        "rain" -> WeatherCondition.RAIN
        "heavy_rain" -> WeatherCondition.HEAVY_RAIN
        "thunderstorm" -> WeatherCondition.THUNDERSTORM
        "snow" -> WeatherCondition.SNOW
        "fog" -> WeatherCondition.FOG
        "windy" -> WeatherCondition.WINDY
        else -> WeatherCondition.UNKNOWN
    }
}

object AiConfigHolder {
    var currentConfig: com.caelora.app.data.model.AiConfig? = null
}
