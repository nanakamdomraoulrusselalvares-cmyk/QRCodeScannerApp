package com.kelly.qrcodescanner.data.local

import androidx.room.*
import com.kelly.qrcodescanner.data.model.QRCodeType
import com.kelly.qrcodescanner.data.model.ScanRecord
import kotlinx.coroutines.flow.Flow

// ─── Type Converters ────────────────────────────────────────────────────────

class Converters {
    @TypeConverter
    fun fromQRCodeType(type: QRCodeType): String = type.name

    @TypeConverter
    fun toQRCodeType(name: String): QRCodeType =
        QRCodeType.entries.firstOrNull { it.name == name } ?: QRCodeType.UNKNOWN
}

// ─── DAO ────────────────────────────────────────────────────────────────────

@Dao
interface ScanHistoryDao {

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentScans(limit: Int = 5): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scan_history WHERE id = :id")
    suspend fun getScanById(id: Long): ScanRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: ScanRecord): Long

    @Update
    suspend fun updateScan(scan: ScanRecord)

    @Delete
    suspend fun deleteScan(scan: ScanRecord)

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun deleteScanById(id: Long)

    @Query("DELETE FROM scan_history")
    suspend fun deleteAllScans()

    @Query("SELECT COUNT(*) FROM scan_history")
    suspend fun getCount(): Int

    @Query("SELECT * FROM scan_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteScans(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scan_history WHERE content LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchScans(query: String): Flow<List<ScanRecord>>
}

// ─── Database ────────────────────────────────────────────────────────────────

@Database(
    entities = [ScanRecord::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class QRScannerDatabase : RoomDatabase() {
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        const val DATABASE_NAME = "qr_scanner_db"
    }
}
