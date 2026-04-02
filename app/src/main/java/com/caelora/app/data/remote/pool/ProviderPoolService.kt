package com.caelora.app.data.remote.pool

import com.caelora.app.data.model.AuthType
import com.caelora.app.data.model.LocationMode
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderKind
import com.caelora.app.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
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
                Request.Builder().url(Constants.PROVIDER_POOL_URL).build()
            ).execute()
            if (!response.isSuccessful) return@withContext emptyList()
            val body = response.body?.string() ?: return@withContext emptyList()
            val root = json.parseToJsonElement(body).jsonObject
            val arr = root["providers"]?.jsonArray ?: return@withContext emptyList()

            arr.mapNotNull { el ->
                try {
                    val o = el.jsonObject
                    Provider(
                        id = o["id"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        displayName = o["displayName"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                        kind = enumSafe(o["kind"]?.jsonPrimitive?.content, ProviderKind.JSON_API),
                        authType = enumSafe(o["authType"]?.jsonPrimitive?.content, AuthType.NONE),
                        authParamName = o["authParamName"]?.jsonPrimitive?.content,
                        authHeaderName = o["authHeaderName"]?.jsonPrimitive?.content,
                        locationMode = enumSafe(o["locationMode"]?.jsonPrimitive?.content, LocationMode.LAT_LON),
                        baseUrl = o["baseUrl"]?.jsonPrimitive?.content ?: "",
                        requestTemplate = o["requestTemplate"]?.jsonPrimitive?.content,
                        supportsCurrent = o["supportsCurrent"]?.jsonPrimitive?.booleanOrNull ?: true,
                        supportsHourly = o["supportsHourly"]?.jsonPrimitive?.booleanOrNull ?: false,
                        supportsDaily = o["supportsDaily"]?.jsonPrimitive?.booleanOrNull ?: false,
                        docsUrl = o["docsUrl"]?.jsonPrimitive?.content,
                        requiresApiKey = o["requiresApiKey"]?.jsonPrimitive?.booleanOrNull ?: false,
                        isEnabled = false, isDefault = false, isBuiltIn = false
                    )
                } catch (e: Exception) { null }
            }
        } catch (e: Exception) { emptyList() }
    }

    private inline fun <reified T : Enum<T>> enumSafe(value: String?, default: T): T =
        try { value?.let { enumValueOf<T>(it) } ?: default } catch (e: Exception) { default }
}
