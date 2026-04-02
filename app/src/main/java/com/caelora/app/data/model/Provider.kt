package com.caelora.app.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ProviderKind {
    JSON_API, GRAPHQL_API, SCRAPING
}

@Serializable
enum class AuthType {
    NONE, QUERY_PARAM, HEADER, BEARER
}

@Serializable
enum class LocationMode {
    LAT_LON, CITY_NAME, Q_PARAM, LOCATION_KEY_CHAIN, POINTS_CHAIN
}

@Serializable
data class Provider(
    val id: String = "",
    val displayName: String = "",
    val kind: ProviderKind = ProviderKind.JSON_API,
    val authType: AuthType = AuthType.NONE,
    val authParamName: String? = null,
    val authHeaderName: String? = null,
    val locationMode: LocationMode = LocationMode.LAT_LON,
    val baseUrl: String = "",
    val requestTemplate: String? = null,
    val supportsCurrent: Boolean = true,
    val supportsHourly: Boolean = false,
    val supportsDaily: Boolean = false,
    val supportsAlerts: Boolean = false,
    val regionScope: String? = null,
    val docsUrl: String? = null,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = false,
    val isBuiltIn: Boolean = false,
    val requiresApiKey: Boolean = false,
    val apiKey: String = ""
) {
    val hasApiKey: Boolean get() = apiKey.isNotBlank()
    val isReady: Boolean get() = !requiresApiKey || hasApiKey
}
