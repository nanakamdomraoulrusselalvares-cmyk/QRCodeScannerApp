package com.kelly.qrcodescanner.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.kelly.qrcodescanner.data.model.QRCodeType

/**
 * Utility helpers for QR code type detection and content parsing.
 */
object QRCodeUtils {

    /**
     * Detects the type/format of a decoded QR code string.
     */
    fun detectType(content: String): QRCodeType {
        return when {
            content.startsWith("http://", ignoreCase = true) ||
            content.startsWith("https://", ignoreCase = true) -> QRCodeType.URL

            content.startsWith("mailto:", ignoreCase = true) -> QRCodeType.EMAIL

            content.startsWith("tel:", ignoreCase = true) -> QRCodeType.PHONE

            content.startsWith("smsto:", ignoreCase = true) ||
            content.startsWith("sms:", ignoreCase = true) -> QRCodeType.SMS

            content.startsWith("WIFI:", ignoreCase = true) -> QRCodeType.WIFI

            content.startsWith("BEGIN:VCARD", ignoreCase = true) -> QRCodeType.CONTACT

            content.startsWith("geo:", ignoreCase = true) -> QRCodeType.GEO

            content.startsWith("BEGIN:VCALENDAR", ignoreCase = true) -> QRCodeType.CALENDAR

            else -> QRCodeType.TEXT
        }
    }

    /**
     * Returns a user-friendly label for a QR code type.
     */
    fun typeLabel(type: QRCodeType): String = when (type) {
        QRCodeType.URL -> "Website URL"
        QRCodeType.TEXT -> "Plain Text"
        QRCodeType.EMAIL -> "Email Address"
        QRCodeType.PHONE -> "Phone Number"
        QRCodeType.SMS -> "SMS Message"
        QRCodeType.WIFI -> "Wi-Fi Network"
        QRCodeType.CONTACT -> "Contact Card"
        QRCodeType.GEO -> "Location"
        QRCodeType.CALENDAR -> "Calendar Event"
        QRCodeType.UNKNOWN -> "Unknown"
    }

    /**
     * Returns the emoji icon for a QR code type (used in UI).
     */
    fun typeIcon(type: QRCodeType): String = when (type) {
        QRCodeType.URL -> "🌐"
        QRCodeType.TEXT -> "📝"
        QRCodeType.EMAIL -> "✉️"
        QRCodeType.PHONE -> "📞"
        QRCodeType.SMS -> "💬"
        QRCodeType.WIFI -> "📶"
        QRCodeType.CONTACT -> "👤"
        QRCodeType.GEO -> "📍"
        QRCodeType.CALENDAR -> "📅"
        QRCodeType.UNKNOWN -> "❓"
    }
}

/**
 * Generates QR code bitmaps using the ZXing library.
 */
object QRCodeGenerator {

    /**
     * Generates a QR code [Bitmap] from the given [content] string.
     * @param content The data to encode.
     * @param width   Width of the output bitmap in pixels (default 512).
     * @param height  Height of the output bitmap in pixels (default 512).
     * @param foregroundColor Foreground (dark) color (default black).
     * @param backgroundColor Background (light) color (default white).
     * @return A [Bitmap] containing the QR code, or null on failure.
     */
    fun generate(
        content: String,
        width: Int = 512,
        height: Int = 512,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap? {
        if (content.isBlank()) return null

        return try {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1
            )
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                width,
                height,
                hints
            )
            bitMatrixToBitmap(bitMatrix, foregroundColor, backgroundColor)
        } catch (e: WriterException) {
            e.printStackTrace()
            null
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            null
        }
    }

    private fun bitMatrixToBitmap(
        matrix: BitMatrix,
        foregroundColor: Int,
        backgroundColor: Int
    ): Bitmap {
        val width = matrix.width
        val height = matrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (matrix[x, y]) foregroundColor else backgroundColor)
            }
        }
        return bitmap
    }
}
