package com.kelly.qrcodescanner.ui.generator

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelly.qrcodescanner.utils.QRCodeGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class GeneratorUiState(
    val inputText: String = "",
    val generatedBitmap: Bitmap? = null,
    val isGenerating: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GeneratorViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState())
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    fun updateInputText(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text, error = null)
    }

    fun generateQRCode() {
        val content = _uiState.value.inputText.trim()
        if (content.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please enter some content first.")
            return
        }

        _uiState.value = _uiState.value.copy(isGenerating = true, error = null)

        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                QRCodeGenerator.generate(content, width = 600, height = 600)
            }
            _uiState.value = _uiState.value.copy(
                isGenerating = false,
                generatedBitmap = bitmap,
                error = if (bitmap == null) "Failed to generate QR code. Try different content." else null
            )
        }
    }

    fun clearResult() {
        _uiState.value = _uiState.value.copy(generatedBitmap = null)
    }
}
