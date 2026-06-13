package com.example.myprofile.di

import com.example.myprofile.database.DatabaseDriverFactory
import com.example.myprofile.platform.BatteryInfo
import com.example.myprofile.platform.DeviceInfo
import com.example.myprofile.platform.NetworkMonitor
import org.koin.dsl.module

/**
 * iOS actual for platformModule.
 * Provides iOS-specific singletons for database driver and platform services.
 */
actual val platformModule = module {
    single { DatabaseDriverFactory() }
    single { DeviceInfo() }
    single { NetworkMonitor() }
    single { BatteryInfo() }
}
