package com.caelora.app.ui.onboarding

import android.location.Geocoder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.City
import com.caelora.app.data.repository.AiRepository
import com.caelora.app.data.repository.SettingsRepository
import com.caelora.app.util.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

data class OnboardingState(
    val currentPage: Int = 0,
    val selectedAiProvider: AiProvider = AiProvider.OPENROUTER,
    val apiKey: String = "",
    val locationName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isLocationLoading: Boolean = false,
    val locationError: String? = null,
    val searchResults: List<City> = emptyList()
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository,
    private val locationHelper: LocationHelper,
    private val client: OkHttpClient,
    private val json: Json
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun nextPage() {
        _state.value = _state.value.copy(
            currentPage = (_state.value.currentPage + 1).coerceAtMost(2)
        )
    }

    fun previousPage() {
        _state.value = _state.value.copy(
            currentPage = (_state.value.currentPage - 1).coerceAtLeast(0)
        )
    }

    fun selectAiProvider(provider: AiProvider) {
        _state.value = _state.value.copy(selectedAiProvider = provider)
    }

    fun updateApiKey(key: String) {
        _state.value = _state.value.copy(apiKey = key)
    }

    fun requestLocation() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLocationLoading = true, locationError = null)
            try {
                val location = locationHelper.getCurrentLocation()
                if (location != null) {
                    val cityName = reverseGeocode(location.latitude, location.longitude)
                    _state.value = _state.value.copy(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        locationName = cityName,
                        isLocationLoading = false
                    )
                } else {
                    _state.value = _state.value.copy(
                        isLocationLoading = false,
                        locationError = "Could not get location. Please search for your city."
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLocationLoading = false,
                    locationError = "Location error: ${e.message}"
                )
            }
        }
    }

    fun searchCity(query: String): List<City> {
        var results: List<City> = emptyList()
        viewModelScope.launch {
            results = performCitySearch(query)
            _state.value = _state.value.copy(searchResults = results)
        }
        return _state.value.searchResults
    }

    fun selectCity(city: City) {
        _state.value = _state.value.copy(
            locationName = city.name,
            latitude = city.latitude,
            longitude = city.longitude
        )
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val s = _state.value

            if (s.apiKey.isNotBlank()) {
                aiRepository.saveAiConfig(
                    AiConfig(
                        provider = s.selectedAiProvider,
                        apiKey = s.apiKey,
                        model = s.selectedAiProvider.defaultModel
                    )
                )
            }

            if (s.latitude != 0.0 && s.longitude != 0.0) {
                settingsRepository.setLocation(s.locationName, s.latitude, s.longitude)
            }

            settingsRepository.completeOnboarding()
        }
    }

    private suspend fun performCitySearch(query: String): List<City> =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=$query&count=10&language=en&format=json"
                val response = client.newCall(
                    Request.Builder().url(url).build()
                ).execute()

                if (!response.isSuccessful) return@withContext emptyList()

                val body = response.body?.string() ?: return@withContext emptyList()
                val root = json.parseToJsonElement(body).jsonObject
                val resultsArr = root["results"]?.jsonArray ?: return@withContext emptyList()

                resultsArr.mapNotNull { element ->
                    try {
                        val obj = element.jsonObject
                        City(
                            name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                            country = obj["country"]?.jsonPrimitive?.content ?: "",
                            state = obj["admin1"]?.jsonPrimitive?.content ?: "",
                            latitude = obj["latitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                            longitude = obj["longitude"]?.jsonPrimitive?.doubleOrNull ?: return@mapNotNull null,
                            timezone = obj["timezone"]?.jsonPrimitive?.content ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            } catch (e: Exception) {
                emptyList()
            }
        }

    private suspend fun reverseGeocode(lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            try {
                val url = "https://geocoding-api.open-meteo.com/v1/search?name=${lat.toInt()}&count=1&language=en&format=json"
                // Simple fallback - use coordinates as name
                "%.2f, %.2f".format(lat, lon)
            } catch (e: Exception) {
                "%.2f, %.2f".format(lat, lon)
            }
        }
}
