package com.caelora.app.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val AI_PROVIDER = stringPreferencesKey("ai_provider")
        private val AI_API_KEY = stringPreferencesKey("ai_api_key")
        private val AI_MODEL = stringPreferencesKey("ai_model")
        private val LOCATION_NAME = stringPreferencesKey("location_name")
        private val LATITUDE = doublePreferencesKey("latitude")
        private val LONGITUDE = doublePreferencesKey("longitude")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val isOnboardingCompleted: Flow<Boolean> = dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    val aiConfig: Flow<AiConfig> = dataStore.data.map { prefs ->
        val provider = try {
            AiProvider.valueOf(prefs[AI_PROVIDER] ?: AiProvider.OPENROUTER.name)
        } catch (e: Exception) {
            AiProvider.OPENROUTER
        }
        AiConfig(
            provider = provider,
            apiKey = prefs[AI_API_KEY] ?: "",
            model = prefs[AI_MODEL] ?: provider.defaultModel
        )
    }

    val locationName: Flow<String> = dataStore.data
        .map { it[LOCATION_NAME] ?: "" }

    val latitude: Flow<Double> = dataStore.data
        .map { it[LATITUDE] ?: 0.0 }

    val longitude: Flow<Double> = dataStore.data
        .map { it[LONGITUDE] ?: 0.0 }

    val themeMode: Flow<String> = dataStore.data
        .map { it[THEME_MODE] ?: "auto" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAiConfig(config: AiConfig) {
        dataStore.edit { prefs ->
            prefs[AI_PROVIDER] = config.provider.name
            prefs[AI_API_KEY] = config.apiKey
            prefs[AI_MODEL] = config.model
        }
    }

    suspend fun setLocation(name: String, lat: Double, lon: Double) {
        dataStore.edit { prefs ->
            prefs[LOCATION_NAME] = name
            prefs[LATITUDE] = lat
            prefs[LONGITUDE] = lon
        }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[THEME_MODE] = mode }
    }
}
