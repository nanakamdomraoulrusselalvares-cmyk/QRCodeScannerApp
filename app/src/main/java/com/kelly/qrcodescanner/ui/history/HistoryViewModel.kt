package com.kelly.qrcodescanner.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelly.qrcodescanner.data.model.ScanRecord
import com.kelly.qrcodescanner.data.repository.QRScannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val scans: List<ScanRecord> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val showClearDialog: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: QRScannerRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _showClearDialog = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> = combine(
        _searchQuery.flatMapLatest { query ->
            if (query.isBlank()) repository.getAllScans()
            else repository.searchScans(query)
        },
        _searchQuery,
        _showClearDialog
    ) { scans, query, showDialog ->
        HistoryUiState(
            scans = scans,
            searchQuery = query,
            showClearDialog = showDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState(isLoading = true)
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun requestClearHistory() {
        _showClearDialog.value = true
    }

    fun dismissClearDialog() {
        _showClearDialog.value = false
    }

    fun confirmClearHistory() {
        viewModelScope.launch {
            repository.deleteAllScans()
            _showClearDialog.value = false
        }
    }

    fun deleteScan(scan: ScanRecord) {
        viewModelScope.launch {
            repository.deleteScan(scan)
        }
    }

    fun toggleFavorite(scan: ScanRecord) {
        viewModelScope.launch {
            repository.updateScan(scan.copy(isFavorite = !scan.isFavorite))
        }
    }
}
