package com.caelora.app.data.remote.ai

import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.WeatherData
import com.caelora.app.data.remote.ai.models.AiRequest
import com.caelora.app.data.remote.ai.models.AiResponse
import com.caelora.app.data.remote.ai.models.GeminiContent
import com.caelora.app.data.remote.ai.models.GeminiPart
import com.caelora.app.data.remote.ai.models.GeminiRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
                AiProvider.OPENROUTER, AiProvider.GROQ -> {
                    callOpenAiCompatible(config, prompt)
                }
                AiProvider.GEMINI -> {
                    callGemini(config, prompt)
                }
            }

            parseAiResponse(responseText)
        } catch (e: Exception) {
            e.printStackTrace()
            AiResponse(
                summary = "Unable to generate AI analysis. Showing raw data from providers.",
                recommendations = listOf("Check your AI API key in settings"),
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
                if (data.description.isNotEmpty()) appendLine("Description: ${data.description}")
                if (data.dailyForecast.isNotEmpty()) {
                    appendLine("Daily forecast:")
                    data.dailyForecast.take(3).forEach { day ->
                        appendLine("  ${day.date}: ${day.tempMin}°-${day.tempMax}°C, ${day.condition}")
                    }
                }
            }
        }

        return """You are a weather analyst AI. Analyze the following weather data from multiple providers for $location and create a consolidated report.

DATA FROM PROVIDERS:
$providerInfo

Respond ONLY in valid JSON format with these exact keys:
{
  "summary": "A natural language weather summary in 2-3 sentences. Be conversational and helpful.",
  "recommendations": ["recommendation 1", "recommendation 2", "recommendation 3"],
  "consolidated_temp": <best estimate temperature as number>,
  "consolidated_feels_like": <best estimate feels-like as number>,
  "consolidated_humidity": <best estimate humidity as integer>,
  "consolidated_wind": <best estimate wind speed as number>,
  "consolidated_condition": "<one of: clear, partly_cloudy, cloudy, rain, heavy_rain, drizzle, thunderstorm, snow, fog, windy>",
  "confidence": <confidence score 1-100 based on provider agreement>
}"""
    }

    private fun callOpenAiCompatible(config: AiConfig, prompt: String): String {
        val request = AiRequest(
            model = config.model,
            messages = listOf(
                AiRequest.Message(role = "user", content = prompt)
            ),
            temperature = 0.3,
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
            throw Exception("AI API error ${response.code}: $body")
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
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            )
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
            throw Exception("Gemini API error ${response.code}: $body")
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
        return try {
            val cleaned = responseText
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val obj = json.parseToJsonElement(cleaned).jsonObject

            AiResponse(
                summary = obj["summary"]?.jsonPrimitive?.content ?: "",
                recommendations = obj["recommendations"]?.jsonArray
                    ?.map { it.jsonPrimitive.content } ?: emptyList(),
                consolidatedTemp = obj["consolidated_temp"]?.jsonPrimitive?.content?.toDoubleOrNull(),
                consolidatedFeelsLike = obj["consolidated_feels_like"]?.jsonPrimitive?.content?.toDoubleOrNull(),
                consolidatedHumidity = obj["consolidated_humidity"]?.jsonPrimitive?.content?.toIntOrNull(),
                consolidatedWind = obj["consolidated_wind"]?.jsonPrimitive?.content?.toDoubleOrNull(),
                consolidatedCondition = obj["consolidated_condition"]?.jsonPrimitive?.content,
                confidence = obj["confidence"]?.jsonPrimitive?.content?.toIntOrNull() ?: 50
            )
        } catch (e: Exception) {
            AiResponse(
                summary = responseText.take(500),
                recommendations = emptyList(),
                confidence = 30
            )
        }
    }
}
