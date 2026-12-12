package com.caelora.app.data.remote.ai

import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.WeatherData
import com.caelora.app.data.remote.ai.AiResponseParser.doubleField
import com.caelora.app.data.remote.ai.AiResponseParser.intField
import com.caelora.app.data.remote.ai.AiResponseParser.stringField
import com.caelora.app.data.remote.ai.models.AiRequest
import com.caelora.app.data.remote.ai.models.AiResponse
import com.caelora.app.data.remote.ai.models.GeminiContent
import com.caelora.app.data.remote.ai.models.GeminiPart
import com.caelora.app.data.remote.ai.models.GeminiRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiService @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun analyzeWeather(
        config: AiConfig,
        providerDataList: List<WeatherData>,
        locationName: String
    ): AiResponse = withContext(Dispatchers.IO) {
        try {
            val prompt = buildPrompt(providerDataList, locationName)
            val responseText = when (config.provider) {
                AiProvider.OPENROUTER, AiProvider.GROQ -> callOpenAiCompatible(config, prompt)
                AiProvider.GEMINI -> callGemini(config, prompt)
            }
            parseAiResponse(responseText)
        } catch (e: Exception) {
            e.printStackTrace()
            AiResponse(
                summary = "AI analysis failed: ${e.message}",
                recommendations = listOf("Check your AI API key in settings", e.javaClass.simpleName),
                confidence = 0
            )
        }
    }

    private fun buildPrompt(dataList: List<WeatherData>, location: String): String {
        val providerInfo = dataList.joinToString("\n\n") { data ->
            buildString {
                appendLine("--- ${data.providerName} ---")
                data.temperature?.let { appendLine("Temperature: ${it}°C") }
                data.feelsLike?.let { appendLine("Feels like: ${it}°C") }
                data.humidity?.let { appendLine("Humidity: $it%") }
                data.pressure?.let { appendLine("Pressure: ${it} hPa") }
                data.windSpeed?.let { appendLine("Wind: ${it} m/s") }
                data.windDirection?.let { appendLine("Wind direction: $it°") }
                data.uvIndex?.let { appendLine("UV Index: $it") }
                data.cloudCover?.let { appendLine("Cloud cover: $it%") }
                data.visibility?.let { appendLine("Visibility: ${it} km") }
                data.dewPoint?.let { appendLine("Dew point: ${it}°C") }
                if (data.description.isNotEmpty()) appendLine("Description: ${data.description.take(200)}")
                if (data.dailyForecast.isNotEmpty()) {
                    appendLine("Daily forecast:")
                    data.dailyForecast.take(3).forEach { day ->
                        appendLine("  ${day.date}: ${day.tempMin}°-${day.tempMax}°C")
                    }
                }
            }
        }

        return """You are a weather data consolidation engine. Analyze weather data from multiple providers for $location.

RULES:
1. Output ONLY valid JSON. No markdown, no explanation, no code blocks.
2. Average values when providers agree. Weight providers with more data higher.
3. All temperatures in Celsius, wind in m/s.

DATA:
$providerInfo

RESPOND WITH THIS EXACT JSON STRUCTURE:
{"summary":"2-3 sentence weather summary","recommendations":["rec1","rec2","rec3"],"consolidated_temp":NUMBER,"consolidated_feels_like":NUMBER,"consolidated_humidity":INTEGER,"consolidated_wind":NUMBER,"consolidated_condition":"clear|partly_cloudy|cloudy|rain|heavy_rain|drizzle|thunderstorm|snow|fog|windy","confidence":1-100}"""
    }

    private fun callOpenAiCompatible(config: AiConfig, prompt: String): String {
        val request = AiRequest(
            model = config.model,
            messages = listOf(AiRequest.Message(role = "user", content = prompt)),
            temperature = 0.1,
            maxTokens = 800
        )

        val requestBody = json.encodeToString(request)
            .toRequestBody("application/json".toMediaType())

        val httpRequest = Request.Builder()
            .url("${config.provider.baseUrl}chat/completions")
            .header("Authorization", "Bearer ${config.apiKey}")
            .header("Content-Type", "application/json")
            .apply {
                if (config.provider == AiProvider.OPENROUTER) {
                    header("HTTP-Referer", "https://github.com/omersusin/caelora")
                    header("X-Title", "Caelora Weather")
                }
            }
            .post(requestBody)
            .build()

        val response = client.newCall(httpRequest).execute()
        val body = response.body?.string() ?: throw Exception("Empty response")

        if (!response.isSuccessful) {
            val errorHint = when {
                response.code == 404 && body.contains("guardrail") ->
                    "OpenRouter: Go to openrouter.ai/settings/privacy and allow data usage, or try a different model"
                response.code == 404 && body.contains("No endpoints") ->
                    "Model '${config.model}' is unavailable. Try: google/gemini-2.0-flash-exp:free"
                response.code == 401 -> "Invalid API key"
                response.code == 429 -> "Rate limited. Wait and retry"
                response.code == 402 -> "Insufficient credits. Use a free model"
                else -> "HTTP ${response.code}"
            }
            throw Exception("$errorHint")
        }

        val root = json.parseToJsonElement(body).jsonObject
        return root["choices"]?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("message")?.jsonObject
            ?.get("content")?.jsonPrimitive?.content
            ?: throw Exception("Could not parse AI response")
    }

    private fun callGemini(config: AiConfig, prompt: String): String {
        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
        )

        val requestBody = json.encodeToString(request)
            .toRequestBody("application/json".toMediaType())

        val url = "${config.provider.baseUrl}models/${config.model}:generateContent?key=${config.apiKey}"

        val httpRequest = Request.Builder()
            .url(url)
            .header("Content-Type", "application/json")
            .post(requestBody)
            .build()

        val response = client.newCall(httpRequest).execute()
        val body = response.body?.string() ?: throw Exception("Empty response")

        if (!response.isSuccessful) {
            throw Exception("Gemini API error ${response.code}: ${body.take(200)}")
        }

        val root = json.parseToJsonElement(body).jsonObject
        return root["candidates"]?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray
            ?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.content
            ?: throw Exception("Could not parse Gemini response")
    }

    private fun parseAiResponse(responseText: String): AiResponse {
        val jsonStr = AiResponseParser.extractJson(responseText)
            ?: return AiResponse(summary = responseText.take(500), confidence = 30)

        return try {
            val obj = json.parseToJsonElement(jsonStr).jsonObject

            AiResponse(
                summary = obj.stringField("summary") ?: "",
                recommendations = obj["recommendations"]?.jsonArray
                    ?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList(),
                consolidatedTemp = obj.doubleField("consolidated_temp"),
                consolidatedFeelsLike = obj.doubleField("consolidated_feels_like"),
                consolidatedHumidity = obj.intField("consolidated_humidity"),
                consolidatedWind = obj.doubleField("consolidated_wind"),
                consolidatedCondition = obj.stringField("consolidated_condition"),
                confidence = obj.intField("confidence") ?: 50
            )
        } catch (e: Exception) {
            AiResponse(summary = responseText.take(500), confidence = 30)
        }
    }
}
