package com.caelora.app.data.remote.ai.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double = 0.3,
    @SerialName("max_tokens")
    val maxTokens: Int = 800
) {
    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}

@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>
)

@Serializable
data class GeminiPart(
    val text: String
)
