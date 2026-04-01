package com.caelora.app.data.repository

import com.caelora.app.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val preferences: UserPreferences
) {
    val isOnboardingCompleted: Flow<Boolean> = preferences.isOnboardingCompleted
    val locationName: Flow<String> = preferences.locationName
    val latitude: Flow<Double> = preferences.latitude
    val longitude: Flow<Double> = preferences.longitude
    val themeMode: Flow<String> = preferences.themeMode

    suspend fun completeOnboarding() {
        preferences.setOnboardingCompleted(true)
    }

    suspend fun setLocation(name: String, lat: Double, lon: Double) {
        preferences.setLocation(name, lat, lon)
    }

    suspend fun setThemeMode(mode: String) {
        preferences.setThemeMode(mode)
    }
}
