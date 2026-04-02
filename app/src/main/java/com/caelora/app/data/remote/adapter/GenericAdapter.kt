package com.caelora.app.data.remote.adapter

import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GenericAdapter @Inject constructor(
    private val client: OkHttpClient
) : WeatherProviderAdapter {

    override val providerId = "generic"

    override suspend fun fetch(provider: Provider, ctx: ProviderRequestContext): WeatherData? =
        withContext(Dispatchers.IO) {
            try {
                val url = (provider.requestTemplate ?: provider.baseUrl)
                    .replace("{lat}", ctx.lat.toString())
                    .replace("{lon}", ctx.lon.toString())
                    .replace("{city}", ctx.city)
                    .replace("{apiKey}", ctx.apiKey ?: provider.apiKey)
                    .replace("{lang}", ctx.lang)

                val builder = Request.Builder().url(url)
                if (provider.authHeaderName != null && provider.apiKey.isNotBlank()) {
                    builder.header(provider.authHeaderName, provider.apiKey)
                }

                val response = client.newCall(builder.build()).execute()
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null

                WeatherData(
                    providerName = provider.displayName,
                    description = body.take(3000),
                    fetchedAt = System.currentTimeMillis()
                )
            } catch (e: Exception) { null }
        }
}
