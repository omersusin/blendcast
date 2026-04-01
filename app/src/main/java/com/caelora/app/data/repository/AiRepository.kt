package com.caelora.app.data.repository

import com.caelora.app.data.local.preferences.UserPreferences
import com.caelora.app.data.model.AiConfig
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor(
    private val preferences: UserPreferences
) {
    val aiConfig: Flow<AiConfig> = preferences.aiConfig

    suspend fun saveAiConfig(config: AiConfig) {
        preferences.setAiConfig(config)
    }
}
