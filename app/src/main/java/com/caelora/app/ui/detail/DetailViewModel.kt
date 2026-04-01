package com.caelora.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.model.WeatherData
import com.caelora.app.data.model.WeatherReport
import com.caelora.app.data.repository.AiRepository
import com.caelora.app.data.repository.SettingsRepository
import com.caelora.app.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val report: WeatherReport? = null,
    val providerData: List<WeatherData> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val settingsRepository: SettingsRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val locationName = settingsRepository.locationName.first()
                val lat = settingsRepository.latitude.first()
                val lon = settingsRepository.longitude.first()
                val aiConfig = aiRepository.aiConfig.first()

                val report = weatherRepository.getWeatherReport(
                    lat = lat,
                    lon = lon,
                    cityName = locationName.ifEmpty { "Unknown" },
                    aiConfig = aiConfig
                )

                _uiState.value = DetailUiState(
                    isLoading = false,
                    report = report,
                    providerData = report.providerData
                )
            } catch (e: Exception) {
                _uiState.value = DetailUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
