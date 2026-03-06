package com.kelly.qrcodescanner.ui.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelly.qrcodescanner.data.model.ScanRecord
import com.kelly.qrcodescanner.data.repository.QRScannerRepository
import com.kelly.qrcodescanner.utils.QRCodeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val isScanning: Boolean = true,
    val torchEnabled: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val repository: QRScannerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun toggleTorch() {
        _uiState.value = _uiState.value.copy(torchEnabled = !_uiState.value.torchEnabled)
    }

    fun onScanSuccess(content: String, onResult: (String) -> Unit) {
        if (!_uiState.value.isScanning) return
        _uiState.value = _uiState.value.copy(isScanning = false)

        viewModelScope.launch {
            // Only save to history if the setting is enabled
            val settings = repository.settingsFlow.first()
            if (settings.saveHistory) {
                val record = ScanRecord(
                    content = content,
                    type = QRCodeUtils.detectType(content)
                )
                repository.insertScan(record)
            }
            onResult(content)
        }
    }

    fun resetScanning() {
        _uiState.value = _uiState.value.copy(isScanning = true, error = null)
    }

    fun onError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }
}
