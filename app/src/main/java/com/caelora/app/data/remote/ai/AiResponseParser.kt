package com.caelora.app.data.remote.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object AiResponseParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun extractJson(raw: String): String? {
        if (raw.isBlank()) return null
        val cleaned = raw.trim()

        if (isValidJson(cleaned)) return cleaned

        val codeBlockPatterns = listOf(
            Regex("```json\\s*\\n?(.*?)\\n?```", RegexOption.DOT_MATCHES_ALL),
            Regex("```\\s*\\n?(\\{.*?\\})\\n?```", RegexOption.DOT_MATCHES_ALL),
        )
        for (pattern in codeBlockPatterns) {
            pattern.find(cleaned)?.groupValues?.get(1)?.trim()?.let { extracted ->
                if (isValidJson(extracted)) return extracted
            }
        }

        val jsonObjects = mutableListOf<String>()
        var depth = 0
        var startIndex = -1
        for (i in cleaned.indices) {
            when (cleaned[i]) {
                '{' -> { if (depth == 0) startIndex = i; depth++ }
                '}' -> {
                    depth--
                    if (depth == 0 && startIndex >= 0) {
                        val candidate = cleaned.substring(startIndex, i + 1)
                        if (isValidJson(candidate)) jsonObjects.add(candidate)
                        startIndex = -1
                    }
                }
            }
        }
        return jsonObjects.maxByOrNull { it.length }
    }

    private fun isValidJson(s: String): Boolean = try {
        json.parseToJsonElement(s); true
    } catch (_: Exception) { false }

    fun JsonObject.doubleField(key: String): Double? =
        this[key]?.let {
            if (it is JsonNull) null
            else it.jsonPrimitive.let { p ->
                p.doubleOrNull ?: p.contentOrNull?.toDoubleOrNull()
            }
        }

    fun JsonObject.intField(key: String): Int? =
        this[key]?.let {
            if (it is JsonNull) null
            else it.jsonPrimitive.let { p ->
                p.intOrNull ?: p.contentOrNull?.toIntOrNull()
            }
        }

    fun JsonObject.stringField(key: String): String? =
        this[key]?.let {
            if (it is JsonNull) null
            else it.jsonPrimitive.contentOrNull
        }
}
