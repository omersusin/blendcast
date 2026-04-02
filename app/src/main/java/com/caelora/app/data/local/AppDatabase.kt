package com.caelora.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.caelora.app.data.local.dao.ProviderDao
import com.caelora.app.data.local.entity.ProviderEntity

@Database(
    entities = [ProviderEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun providerDao(): ProviderDao

    companion object {
        fun getDefaultProviders(): List<ProviderEntity> = listOf(
            ProviderEntity(
                id = "open_meteo",
                displayName = "Open-Meteo",
                kind = "JSON_API",
                authType = "NONE",
                locationMode = "LAT_LON",
                baseUrl = "https://api.open-meteo.com/v1/forecast",
                supportsCurrent = true, supportsHourly = true, supportsDaily = true,
                regionScope = "global",
                docsUrl = "https://open-meteo.com/en/docs",
                isEnabled = true, isDefault = true, isBuiltIn = true,
                requiresApiKey = false
            ),
            ProviderEntity(
                id = "wttr_in",
                displayName = "wttr.in",
                kind = "JSON_API",
                authType = "NONE",
                locationMode = "CITY_NAME",
                baseUrl = "https://wttr.in",
                supportsCurrent = true, supportsHourly = false, supportsDaily = true,
                regionScope = "global",
                docsUrl = "https://github.com/chubin/wttr.in",
                isEnabled = true, isDefault = true, isBuiltIn = true,
                requiresApiKey = false
            ),
            ProviderEntity(
                id = "yr_no",
                displayName = "Yr.no (MET Norway)",
                kind = "JSON_API",
                authType = "NONE",
                locationMode = "LAT_LON",
                baseUrl = "https://api.met.no/weatherapi/locationforecast/2.0/compact",
                supportsCurrent = true, supportsHourly = true, supportsDaily = false,
                regionScope = "global",
                docsUrl = "https://developer.yr.no/",
                isEnabled = true, isDefault = true, isBuiltIn = true,
                requiresApiKey = false
            ),
            ProviderEntity(
                id = "weatherapi",
                displayName = "WeatherAPI.com",
                kind = "JSON_API",
                authType = "QUERY_PARAM",
                authParamName = "key",
                locationMode = "Q_PARAM",
                baseUrl = "https://api.weatherapi.com/v1",
                supportsCurrent = true, supportsHourly = true, supportsDaily = true,
                regionScope = "global",
                docsUrl = "https://www.weatherapi.com/docs/",
                isEnabled = false, isDefault = false, isBuiltIn = true,
                requiresApiKey = true
            ),
            ProviderEntity(
                id = "openweather_onecall",
                displayName = "OpenWeather One Call 3.0",
                kind = "JSON_API",
                authType = "QUERY_PARAM",
                authParamName = "appid",
                locationMode = "LAT_LON",
                baseUrl = "https://api.openweathermap.org/data/3.0/onecall",
                supportsCurrent = true, supportsHourly = true, supportsDaily = true,
                supportsAlerts = true,
                regionScope = "global",
                docsUrl = "https://openweathermap.org/api/one-call-3",
                isEnabled = false, isDefault = false, isBuiltIn = true,
                requiresApiKey = true
            ),
            ProviderEntity(
                id = "visual_crossing",
                displayName = "Visual Crossing",
                kind = "JSON_API",
                authType = "QUERY_PARAM",
                authParamName = "key",
                locationMode = "LAT_LON",
                baseUrl = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline",
                supportsCurrent = true, supportsHourly = true, supportsDaily = true,
                regionScope = "global",
                docsUrl = "https://www.visualcrossing.com/resources/documentation/weather-api/timeline-weather-api/",
                isEnabled = false, isDefault = false, isBuiltIn = true,
                requiresApiKey = true
            )
        )
    }
}
