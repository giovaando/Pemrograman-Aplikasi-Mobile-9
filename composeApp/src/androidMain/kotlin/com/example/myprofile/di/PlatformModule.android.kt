package com.example.myprofile.di

import com.example.myprofile.database.DatabaseDriverFactory
import com.example.myprofile.platform.BatteryInfo
import com.example.myprofile.platform.DeviceInfo
import com.example.myprofile.platform.NetworkMonitor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Android actual for platformModule.
 * Provides platform-specific singletons:
 *  - DatabaseDriverFactory (needs Android Context)
 *  - DeviceInfo, NetworkMonitor, BatteryInfo
 */
actual val platformModule = module {
    single { DatabaseDriverFactory(androidContext()) }
    single { DeviceInfo() }
    single { NetworkMonitor() }
    single { BatteryInfo() }
}
