package com.kelly.qrcodescanner

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class. Must be annotated with @HiltAndroidApp for Hilt DI injection.
 */
@HiltAndroidApp
class QRScannerApplication : Application()
