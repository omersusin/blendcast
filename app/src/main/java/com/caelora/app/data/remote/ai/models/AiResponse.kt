package com.caelora.app.data.remote.ai.models

data class AiResponse(
    val summary: String = "",
    val recommendations: List<String> = emptyList(),
    val consolidatedTemp: Double? = null,
    val consolidatedFeelsLike: Double? = null,
    val consolidatedHumidity: Int? = null,
    val consolidatedWind: Double? = null,
    val consolidatedCondition: String? = null,
    val confidence: Int = 0
)
