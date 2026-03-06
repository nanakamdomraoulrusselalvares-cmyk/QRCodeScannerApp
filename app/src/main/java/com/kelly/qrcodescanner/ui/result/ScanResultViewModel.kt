package com.kelly.qrcodescanner.ui.result

import androidx.lifecycle.ViewModel
import com.kelly.qrcodescanner.data.model.QRCodeType
import com.kelly.qrcodescanner.utils.QRCodeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class ScanResultUiState(
    val content: String = "",
    val type: QRCodeType = QRCodeType.UNKNOWN,
    val typeLabel: String = "",
    val typeIcon: String = ""
)

@HiltViewModel
class ScanResultViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ScanResultUiState())
    val uiState: StateFlow<ScanResultUiState> = _uiState.asStateFlow()

    fun setContent(content: String) {
        val type = QRCodeUtils.detectType(content)
        _uiState.value = ScanResultUiState(
            content = content,
            type = type,
            typeLabel = QRCodeUtils.typeLabel(type),
            typeIcon = QRCodeUtils.typeIcon(type)
        )
    }

    fun isUrl(): Boolean = _uiState.value.type == QRCodeType.URL
}
