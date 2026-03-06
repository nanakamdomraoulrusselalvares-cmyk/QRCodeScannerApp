package com.kelly.qrcodescanner.data.repository

import com.kelly.qrcodescanner.data.model.AppSettings
import com.kelly.qrcodescanner.data.model.ScanRecord
import kotlinx.coroutines.flow.Flow

/**
 * Contract for all data operations in the app.
 * Abstracts the data sources (Room DB + DataStore) from the ViewModels.
 */
interface QRScannerRepository {

    // ── Scan History ──────────────────────────────────────────────────────
    fun getAllScans(): Flow<List<ScanRecord>>
    fun getRecentScans(limit: Int = 5): Flow<List<ScanRecord>>
    fun getFavoriteScans(): Flow<List<ScanRecord>>
    fun searchScans(query: String): Flow<List<ScanRecord>>
    suspend fun getScanById(id: Long): ScanRecord?
    suspend fun insertScan(scan: ScanRecord): Long
    suspend fun updateScan(scan: ScanRecord)
    suspend fun deleteScan(scan: ScanRecord)
    suspend fun deleteScanById(id: Long)
    suspend fun deleteAllScans()

    // ── Settings ──────────────────────────────────────────────────────────
    val settingsFlow: Flow<AppSettings>
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setVibration(enabled: Boolean)
    suspend fun setSound(enabled: Boolean)
    suspend fun setSaveHistory(enabled: Boolean)
    suspend fun setMaxHistoryItems(max: Int)
}
