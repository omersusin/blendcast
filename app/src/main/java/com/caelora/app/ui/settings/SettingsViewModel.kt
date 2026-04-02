package com.caelora.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.AuthType
import com.caelora.app.data.model.City
import com.caelora.app.data.model.LocationMode
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderKind
import com.caelora.app.data.repository.AiRepository
import com.caelora.app.data.repository.ProviderRepository
import com.caelora.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    val showCommunityPool: Boolean = false,
    val isCommunityLoading: Boolean = false,
    val searchResults: List<City> = emptyList(),
    val showBrowser: Boolean = false,
    val browserDetectedSite: DetectedSite? = null
)

data class DetectedSite(
    val url: String,
    val title: String,
    val isWeatherSite: Boolean = false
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
            }.collect { _uiState.value = it }
        }
    }

    fun updateAiProvider(provider: AiProvider) {
        viewModelScope.launch {
            aiRepository.saveAiConfig(
                _uiState.value.aiConfig.copy(provider = provider, model = provider.defaultModel)
            )
        }
    }

    fun updateApiKey(key: String) {
        viewModelScope.launch {
            aiRepository.saveAiConfig(_uiState.value.aiConfig.copy(apiKey = key))
        }
    }

    fun updateAiModel(model: String) {
        viewModelScope.launch {
            aiRepository.saveAiConfig(_uiState.value.aiConfig.copy(model = model))
        }
    }

    fun toggleProvider(provider: Provider) {
        viewModelScope.launch { providerRepository.toggleProvider(provider) }
    }

    fun deleteProvider(provider: Provider) {
        viewModelScope.launch { providerRepository.deleteProvider(provider) }
    }

    fun updateProviderApiKey(providerId: String, key: String) {
        viewModelScope.launch { providerRepository.updateApiKey(providerId, key) }
    }

    fun toggleCommunityPool() {
        val showing = !_uiState.value.showCommunityPool
        _uiState.value = _uiState.value.copy(showCommunityPool = showing)
        if (showing && _uiState.value.communityProviders.isEmpty()) loadCommunityProviders()
    }

    private fun loadCommunityProviders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCommunityLoading = true)
            val providers = providerRepository.getCommunityProviders()
            _uiState.value = _uiState.value.copy(communityProviders = providers, isCommunityLoading = false)
        }
    }

    fun addCommunityProvider(provider: Provider) {
        viewModelScope.launch { providerRepository.addProvider(provider.copy(isEnabled = true)) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun searchCity(query: String) {
        viewModelScope.launch {
            val results = performCitySearch(query)
            _uiState.value = _uiState.value.copy(searchResults = results)
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch { settingsRepository.setLocation(city.name, city.latitude, city.longitude) }
    }

    // === Mini Browser ===
    fun openBrowser() {
        _uiState.value = _uiState.value.copy(showBrowser = true, browserDetectedSite = null)
    }

    fun closeBrowser() {
        _uiState.value = _uiState.value.copy(showBrowser = false, browserDetectedSite = null)
    }

    fun onBrowserPageLoaded(url: String, title: String) {
        val weatherKeywords = listOf(
            "weather", "forecast", "meteo", "hava", "погод",
            "wetter", "météo", "tiempo", "tempo", "väder",
            "climate", "temperature", "rain", "snow", "wind"
        )
        val lowerUrl = url.lowercase()
        val lowerTitle = title.lowercase()
        val isWeather = weatherKeywords.any { it in lowerUrl || it in lowerTitle }

        if (isWeather) {
            _uiState.value = _uiState.value.copy(
                browserDetectedSite = DetectedSite(url = url, title = title, isWeatherSite = true)
            )
        }
    }

    fun confirmAddBrowserSite() {
        val site = _uiState.value.browserDetectedSite ?: return
        viewModelScope.launch {
            val cleanName = site.title.take(30).ifBlank {
                site.url.removePrefix("https://").removePrefix("http://").split("/").first()
            }
            val templateUrl = buildTemplateUrl(site.url)

            providerRepository.addProvider(
                Provider(
                    id = "custom_${System.currentTimeMillis()}",
                    displayName = cleanName,
                    kind = ProviderKind.SCRAPING,
                    authType = AuthType.NONE,
                    locationMode = LocationMode.LAT_LON,
                    baseUrl = templateUrl,
                    requestTemplate = templateUrl,
                    supportsCurrent = true,
                    supportsHourly = true,
                    supportsDaily = true,
                    isEnabled = true,
                    isDefault = false,
                    isBuiltIn = false,
                    requiresApiKey = false
                )
            )
            _uiState.value = _uiState.value.copy(showBrowser = false, browserDetectedSite = null)
        }
    }

    private fun buildTemplateUrl(url: String): String {
        var template = url
        val coordPatterns = listOf(
            Regex("""-?\d{1,3}\.\d{2,8}[,/]-?\d{1,3}\.\d{2,8}"""),
            Regex("""lat[=:]-?\d+\.?\d*"""),
            Regex("""lon[=:]-?\d+\.?\d*"""),
        )
        coordPatterns.forEach { pattern ->
            template = template.replace(pattern) { match ->
                when {
                    "lat" in match.value.lowercase() -> "lat={lat}"
                    "lon" in match.value.lowercase() -> "lon={lon}"
                    match.value.contains(",") -> "{lat},{lon}"
                    match.value.contains("/") -> "{lat}/{lon}"
                    else -> "{lat},{lon}"
                }
            }
        }
        return template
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
