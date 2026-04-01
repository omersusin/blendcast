package com.caelora.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.WeatherReport
import com.caelora.app.data.repository.AiRepository
import com.caelora.app.data.repository.SettingsRepository
import com.caelora.app.data.repository.WeatherRepository
import com.caelora.app.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val report: WeatherReport? = null,
    val locationName: String = "",
    val error: String? = null,
    val lastFetched: Long = 0L
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadWeather()
    }

    fun loadWeather() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val locationName = settingsRepository.locationName.first()
                val lat = settingsRepository.latitude.first()
                val lon = settingsRepository.longitude.first()
                val aiConfig = aiRepository.aiConfig.first()

                if (lat == 0.0 && lon == 0.0 && locationName.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "No location set. Please go to Settings."
                    )
                    return@launch
                }

                val cityName = locationName.ifEmpty { "Unknown" }

                _uiState.value = _uiState.value.copy(locationName = cityName)

                val report = weatherRepository.getWeatherReport(
                    lat = lat,
                    lon = lon,
                    cityName = cityName,
                    aiConfig = aiConfig
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    report = report,
                    locationName = cityName,
                    lastFetched = System.currentTimeMillis()
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load weather: ${e.message}"
                )
            }
        }
    }

    fun refresh() {
        val now = System.currentTimeMillis()
        val last = _uiState.value.lastFetched
        if (now - last > Constants.WEATHER_CACHE_DURATION_MS || _uiState.value.report == null) {
            loadWeather()
        }
    }
}
