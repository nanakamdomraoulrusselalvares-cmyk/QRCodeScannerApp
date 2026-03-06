package com.kelly.qrcodescanner.data.repository

import com.kelly.qrcodescanner.data.local.PreferencesManager
import com.kelly.qrcodescanner.data.local.ScanHistoryDao
import com.kelly.qrcodescanner.data.model.AppSettings
import com.kelly.qrcodescanner.data.model.ScanRecord
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QRScannerRepositoryImpl @Inject constructor(
    private val dao: ScanHistoryDao,
    private val preferencesManager: PreferencesManager
) : QRScannerRepository {

    // ── Scan History ──────────────────────────────────────────────────────

    override fun getAllScans(): Flow<List<ScanRecord>> = dao.getAllScans()

    override fun getRecentScans(limit: Int): Flow<List<ScanRecord>> = dao.getRecentScans(limit)

    override fun getFavoriteScans(): Flow<List<ScanRecord>> = dao.getFavoriteScans()

    override fun searchScans(query: String): Flow<List<ScanRecord>> = dao.searchScans(query)

    override suspend fun getScanById(id: Long): ScanRecord? = dao.getScanById(id)

    override suspend fun insertScan(scan: ScanRecord): Long = dao.insertScan(scan)

    override suspend fun updateScan(scan: ScanRecord) = dao.updateScan(scan)

    override suspend fun deleteScan(scan: ScanRecord) = dao.deleteScan(scan)

    override suspend fun deleteScanById(id: Long) = dao.deleteScanById(id)

    override suspend fun deleteAllScans() = dao.deleteAllScans()

    // ── Settings ──────────────────────────────────────────────────────────

    override val settingsFlow: Flow<AppSettings> = preferencesManager.settingsFlow

    override suspend fun setDarkMode(enabled: Boolean) = preferencesManager.setDarkMode(enabled)

    override suspend fun setVibration(enabled: Boolean) = preferencesManager.setVibration(enabled)

    override suspend fun setSound(enabled: Boolean) = preferencesManager.setSound(enabled)

    override suspend fun setSaveHistory(enabled: Boolean) = preferencesManager.setSaveHistory(enabled)

    override suspend fun setMaxHistoryItems(max: Int) = preferencesManager.setMaxHistoryItems(max)
}
