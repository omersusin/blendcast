package com.caelora.app.data.model

import com.caelora.app.util.Constants
import kotlinx.serialization.Serializable

@Serializable
enum class AiProvider {
    OPENROUTER, GROQ, GEMINI;

    val displayName: String
        get() = when (this) {
            OPENROUTER -> "OpenRouter"
            GROQ -> "Groq"
            GEMINI -> "Google Gemini"
        }

    val baseUrl: String
        get() = when (this) {
            OPENROUTER -> Constants.OPENROUTER_BASE_URL
            GROQ -> Constants.GROQ_BASE_URL
            GEMINI -> Constants.GEMINI_BASE_URL
        }

    val defaultModel: String
        get() = when (this) {
            OPENROUTER -> Constants.DEFAULT_OPENROUTER_MODEL
            GROQ -> Constants.DEFAULT_GROQ_MODEL
            GEMINI -> Constants.DEFAULT_GEMINI_MODEL
        }

    val hint: String
        get() = when (this) {
            OPENROUTER -> "Supports Claude, GPT, Llama and more"
            GROQ -> "Ultra-fast inference with Llama models"
            GEMINI -> "Google AI with generous free tier"
        }
}

@Serializable
data class AiConfig(
    val provider: AiProvider = AiProvider.OPENROUTER,
    val apiKey: String = "",
    val model: String = provider.defaultModel
) {
    val isConfigured: Boolean
        get() = apiKey.isNotBlank()
}
