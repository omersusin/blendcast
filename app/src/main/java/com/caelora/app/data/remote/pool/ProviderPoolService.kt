package com.caelora.app.data.remote.pool

import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderType
import com.caelora.app.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProviderPoolService @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    suspend fun fetchCommunityProviders(): List<Provider> = withContext(Dispatchers.IO) {
        try {
            val response = client.newCall(
                Request.Builder()
                    .url(Constants.PROVIDER_POOL_URL)
                    .build()
            ).execute()

            if (!response.isSuccessful) return@withContext emptyList()

            val body = response.body?.string() ?: return@withContext emptyList()
            val arr = json.parseToJsonElement(body).jsonArray

            arr.mapNotNull { element ->
                try {
                    val obj = element.jsonObject
                    Provider(
                        name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        url = obj["url"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        type = try {
                            ProviderType.valueOf(obj["type"]?.jsonPrimitive?.content ?: "JSON_API")
                        } catch (e: Exception) {
                            ProviderType.JSON_API
                        },
                        isEnabled = false,
                        isDefault = false,
                        isUserAdded = false
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
