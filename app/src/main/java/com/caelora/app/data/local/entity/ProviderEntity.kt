package com.caelora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.caelora.app.data.model.AuthType
import com.caelora.app.data.model.LocationMode
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderKind

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey
    val id: String,
    val displayName: String,
    val kind: String = "JSON_API",
    val authType: String = "NONE",
    val authParamName: String? = null,
    val authHeaderName: String? = null,
    val locationMode: String = "LAT_LON",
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
    fun toProvider(): Provider = Provider(
        id = id,
        displayName = displayName,
        kind = enumSafe(kind, ProviderKind.JSON_API),
        authType = enumSafe(authType, AuthType.NONE),
        authParamName = authParamName,
        authHeaderName = authHeaderName,
        locationMode = enumSafe(locationMode, LocationMode.LAT_LON),
        baseUrl = baseUrl,
        requestTemplate = requestTemplate,
        supportsCurrent = supportsCurrent,
        supportsHourly = supportsHourly,
        supportsDaily = supportsDaily,
        supportsAlerts = supportsAlerts,
        regionScope = regionScope,
        docsUrl = docsUrl,
        isEnabled = isEnabled,
        isDefault = isDefault,
        isBuiltIn = isBuiltIn,
        requiresApiKey = requiresApiKey,
        apiKey = apiKey
    )

    companion object {
        fun fromProvider(p: Provider) = ProviderEntity(
            id = p.id,
            displayName = p.displayName,
            kind = p.kind.name,
            authType = p.authType.name,
            authParamName = p.authParamName,
            authHeaderName = p.authHeaderName,
            locationMode = p.locationMode.name,
            baseUrl = p.baseUrl,
            requestTemplate = p.requestTemplate,
            supportsCurrent = p.supportsCurrent,
            supportsHourly = p.supportsHourly,
            supportsDaily = p.supportsDaily,
            supportsAlerts = p.supportsAlerts,
            regionScope = p.regionScope,
            docsUrl = p.docsUrl,
            isEnabled = p.isEnabled,
            isDefault = p.isDefault,
            isBuiltIn = p.isBuiltIn,
            requiresApiKey = p.requiresApiKey,
            apiKey = p.apiKey
        )

        private inline fun <reified T : Enum<T>> enumSafe(value: String, default: T): T =
            try { enumValueOf<T>(value) } catch (e: Exception) { default }
    }
}
