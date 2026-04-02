package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherData

data class ProviderRequestContext(
    val lat: Double,
    val lon: Double,
    val city: String,
    val lang: String = "en",
    val days: Int = 7,
    val apiKey: String? = null
)

interface WeatherProviderAdapter {
    val providerId: String
    suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData?
}
