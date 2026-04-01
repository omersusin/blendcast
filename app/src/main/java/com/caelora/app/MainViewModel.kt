package com.caelora.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caelora.app.data.repository.ProviderRepository
import com.caelora.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val providerRepository: ProviderRepository
) : ViewModel() {

    val isOnboardingCompleted = settingsRepository.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val themeMode = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "auto")

    init {
        viewModelScope.launch {
            providerRepository.initializeDefaults()
        }
    }
}
