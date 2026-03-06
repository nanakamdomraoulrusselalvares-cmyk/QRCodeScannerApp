package com.kelly.qrcodescanner.data.repository

import com.kelly.qrcodescanner.data.model.AppSettings
import com.kelly.qrcodescanner.data.model.QRCodeType
import com.kelly.qrcodescanner.data.model.ScanRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Mock repository implementation used for:
 * - Compose @Preview functions
 * - Unit tests
 * - Initial app demonstration data
 */
class MockQRScannerRepository : QRScannerRepository {

    private val mockScans = mutableListOf(
        ScanRecord(1, "https://www.google.com", QRCodeType.URL, System.currentTimeMillis() - 60_000),
        ScanRecord(2, "Hello, World! This is a plain text QR code.", QRCodeType.TEXT, System.currentTimeMillis() - 3_600_000),
        ScanRecord(3, "mailto:kelly@example.com", QRCodeType.EMAIL, System.currentTimeMillis() - 86_400_000),
        ScanRecord(4, "tel:+237600000000", QRCodeType.PHONE, System.currentTimeMillis() - 172_800_000),
        ScanRecord(5, "https://github.com/kelly", QRCodeType.URL, System.currentTimeMillis() - 259_200_000, isFavorite = true),
        ScanRecord(6, "WIFI:T:WPA;S:MyNetwork;P:password123;;", QRCodeType.WIFI, System.currentTimeMillis() - 345_600_000),
        ScanRecord(7, "geo:3.848,11.502?q=Yaounde+Cameroon", QRCodeType.GEO, System.currentTimeMillis() - 432_000_000),
    )

    private val scansFlow = MutableStateFlow(mockScans.toList())
    private val settingsState = MutableStateFlow(AppSettings())

    override fun getAllScans(): Flow<List<ScanRecord>> = scansFlow

    override fun getRecentScans(limit: Int): Flow<List<ScanRecord>> =
        scansFlow.map { it.take(limit) }

    override fun getFavoriteScans(): Flow<List<ScanRecord>> =
        scansFlow.map { it.filter { scan -> scan.isFavorite } }

    override fun searchScans(query: String): Flow<List<ScanRecord>> =
        scansFlow.map { it.filter { scan -> scan.content.contains(query, ignoreCase = true) } }

    override suspend fun getScanById(id: Long): ScanRecord? =
        mockScans.firstOrNull { it.id == id }

    override suspend fun insertScan(scan: ScanRecord): Long {
        val newScan = scan.copy(id = (mockScans.maxOfOrNull { it.id } ?: 0) + 1)
        mockScans.add(0, newScan)
        scansFlow.value = mockScans.toList()
        return newScan.id
    }

    override suspend fun updateScan(scan: ScanRecord) {
        val index = mockScans.indexOfFirst { it.id == scan.id }
        if (index != -1) {
            mockScans[index] = scan
            scansFlow.value = mockScans.toList()
        }
    }

    override suspend fun deleteScan(scan: ScanRecord) {
        mockScans.removeIf { it.id == scan.id }
        scansFlow.value = mockScans.toList()
    }

    override suspend fun deleteScanById(id: Long) {
        mockScans.removeIf { it.id == id }
        scansFlow.value = mockScans.toList()
    }

    override suspend fun deleteAllScans() {
        mockScans.clear()
        scansFlow.value = emptyList()
    }

    override val settingsFlow: Flow<AppSettings> = settingsState

    override suspend fun setDarkMode(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(isDarkMode = enabled)
    }

    override suspend fun setVibration(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(vibrationEnabled = enabled)
    }

    override suspend fun setSound(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(soundEnabled = enabled)
    }

    override suspend fun setSaveHistory(enabled: Boolean) {
        settingsState.value = settingsState.value.copy(saveHistory = enabled)
    }

    override suspend fun setMaxHistoryItems(max: Int) {
        settingsState.value = settingsState.value.copy(maxHistoryItems = max)
    }
}
