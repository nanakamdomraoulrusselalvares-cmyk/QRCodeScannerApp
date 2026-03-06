package com.kelly.qrcodescanner.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Represents the type/format of a scanned QR code.
 */
enum class QRCodeType {
    URL,
    TEXT,
    EMAIL,
    PHONE,
    SMS,
    WIFI,
    CONTACT,
    GEO,
    CALENDAR,
    UNKNOWN
}

/**
 * Room entity representing a scanned QR code record stored in local DB.
 */
@Entity(tableName = "scan_history")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val type: QRCodeType = QRCodeType.UNKNOWN,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
) {
    /**
     * Returns a human-readable display timestamp.
     */
    fun formattedDate(): String {
        val date = Date(timestamp)
        val sdf = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
        return sdf.format(date)
    }

    /**
     * Returns a short preview of the content for list display.
     */
    fun contentPreview(maxLength: Int = 60): String {
        return if (content.length > maxLength) content.take(maxLength) + "…"
        else content
    }
}

/**
 * App-wide settings / user preferences model (used with DataStore).
 */
data class AppSettings(
    val isDarkMode: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val saveHistory: Boolean = true,
    val maxHistoryItems: Int = 100
)

/**
 * Lightweight UI state wrapper for async operations.
 */
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
}
