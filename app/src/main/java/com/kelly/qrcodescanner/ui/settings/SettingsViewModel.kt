package com.kelly.qrcodescanner.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelly.qrcodescanner.data.model.AppSettings
import com.kelly.qrcodescanner.data.repository.QRScannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: QRScannerRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun toggleDarkMode(enabled: Boolean) = viewModelScope.launch {
        repository.setDarkMode(enabled)
    }

    fun toggleVibration(enabled: Boolean) = viewModelScope.launch {
        repository.setVibration(enabled)
    }

    fun toggleSound(enabled: Boolean) = viewModelScope.launch {
        repository.setSound(enabled)
    }

    fun toggleSaveHistory(enabled: Boolean) = viewModelScope.launch {
        repository.setSaveHistory(enabled)
    }

    fun clearHistory() = viewModelScope.launch {
        repository.deleteAllScans()
    }
}
