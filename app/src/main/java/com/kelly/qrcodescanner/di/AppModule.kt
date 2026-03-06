package com.kelly.qrcodescanner.di

import android.content.Context
import androidx.room.Room
import com.kelly.qrcodescanner.data.local.PreferencesManager
import com.kelly.qrcodescanner.data.local.QRScannerDatabase
import com.kelly.qrcodescanner.data.local.ScanHistoryDao
import com.kelly.qrcodescanner.data.repository.QRScannerRepository
import com.kelly.qrcodescanner.data.repository.QRScannerRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QRScannerDatabase {
        return Room.databaseBuilder(
            context,
            QRScannerDatabase::class.java,
            QRScannerDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideScanHistoryDao(database: QRScannerDatabase): ScanHistoryDao {
        return database.scanHistoryDao()
    }

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindQRScannerRepository(
        impl: QRScannerRepositoryImpl
    ): QRScannerRepository
}
