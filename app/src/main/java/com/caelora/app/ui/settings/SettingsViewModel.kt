package com.caelora.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.City
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderType
import com.caelora.app.data.repository.AiRepository
import com.caelora.app.data.repository.ProviderRepository
import com.caelora.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

data class SettingsUiState(
    val aiConfig: AiConfig = AiConfig(),
    val providers: List<Provider> = emptyList(),
    val communityProviders: List<Provider> = emptyList(),
    val locationName: String = "",
    val themeMode: String = "auto",
    val showAddProvider: Boolean = false,
    val showCommunityPool: Boolean = false,
    val isCommunityLoading: Boolean = false,
    val newProviderName: String = "",
    val newProviderUrl: String = "",
    val searchResults: List<City> = emptyList()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository,
    private val providerRepository: ProviderRepository,
    private val client: OkHttpClient,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                aiRepository.aiConfig,
                providerRepository.allProviders,
                settingsRepository.locationName,
                settingsRepository.themeMode
            ) { ai, providers, location, theme ->
                _uiState.value.copy(
                    aiConfig = ai,
                    providers = providers,
                    locationName = location,
                    themeMode = theme
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateAiProvider(provider: AiProvider) {
        viewModelScope.launch {
            val current = _uiState.value.aiConfig
            val updated = current.copy(
                provider = provider,
                model = provider.defaultModel
            )
            aiRepository.saveAiConfig(updated)
        }
    }

    fun updateApiKey(key: String) {
        viewModelScope.launch {
            val updated = _uiState.value.aiConfig.copy(apiKey = key)
            aiRepository.saveAiConfig(updated)
        }
    }

    fun updateAiModel(model: String) {
        viewModelScope.launch {
            val updated = _uiState.value.aiConfig.copy(model = model)
            aiRepository.saveAiConfig(updated)
        }
    }

    fun toggleProvider(provider: Provider) {
        viewModelScope.launch {
            providerRepository.toggleProvider(provider)
        }
    }

    fun deleteProvider(provider: Provider) {
        viewModelScope.launch {
            providerRepository.deleteProvider(provider)
        }
    }

    fun showAddProvider(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAddProvider = show)
    }

    fun updateNewProviderName(name: String) {
        _uiState.value = _uiState.value.copy(newProviderName = name)
    }

    fun updateNewProviderUrl(url: String) {
        _uiState.value = _uiState.value.copy(newProviderUrl = url)
    }

    fun addProvider() {
        val state = _uiState.value
        if (state.newProviderName.isBlank() || state.newProviderUrl.isBlank()) return

        viewModelScope.launch {
            providerRepository.addProvider(
                Provider(
                    name = state.newProviderName.trim(),
                    url = state.newProviderUrl.trim(),
                    type = ProviderType.JSON_API,
                    isEnabled = true,
                    isDefault = false,
                    isUserAdded = true
                )
            )
            _uiState.value = _uiState.value.copy(
                showAddProvider = false,
                newProviderName = "",
                newProviderUrl = ""
            )
        }
    }

    fun toggleCommunityPool() {
        val showing = !_uiState.value.showCommunityPool
        _uiState.value = _uiState.value.copy(showCommunityPool = showing)
        if (showing && _uiState.value.communityProviders.isEmpty()) {
            loadCommunityProviders()
        }
    }

    private fun loadCommunityProviders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCommunityLoading = true)
            val providers = providerRepository.getCommunityProviders()
            _uiState.value = _uiState.value.copy(
                communityProviders = providers,
                isCommunityLoading = false
            )
        }
    }

    fun addCommunityProvider(provider: Provider) {
        viewModelScope.launch {
            providerRepository.addProvider(
                provider.copy(isEnabled = true, isUserAdded = true)
            )
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun searchCity(query: String): List<City> {
        viewModelScope.launch {
            val results = performCitySearch(query)
            _uiState.value = _uiState.value.copy(searchResults = results)
        }
        return _uiState.value.searchResults
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            settingsRepository.setLocation(city.name, city.latitude, city.longitude)
        }
    }

    private suspend fun performCitySearch(query: String): List<City> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=$query&count=10&language=en&format=json"
                val response = client.newCall(Request.Builder().url(url).build()).execute()
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val root = json.parseToJsonElement(body).jsonObject
                val arr = root["results"]?.jsonArray ?: return@withContext emptyList()
                arr.mapNotNull { el ->
                    try {
                        val obj = el.jsonObject
                        City(
                            name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                            country = obj["country"]?.jsonPrimitive?.content ?: "",
                            state = obj["admin1"]?.jsonPrimitive?.content ?: "",
                            latitude = obj["latitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                            longitude = obj["longitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                            timezone = obj["timezone"]?.jsonPrimitive?.content ?: ""
                        )
                    } catch (e: Exception) { null }
                }
            } catch (e: Exception) { emptyList() }
        }
}
