package com.example.myprofile.di

import com.example.myprofile.database.DatabaseDriverFactory
import com.example.myprofile.platform.BatteryInfo
import com.example.myprofile.platform.DeviceInfo
import com.example.myprofile.platform.NetworkMonitor
import org.koin.dsl.module

/**
 * JVM (Desktop) actual for platformModule.
 */
actual val platformModule = module {
    single { DatabaseDriverFactory() }
    single { DeviceInfo() }
    single { NetworkMonitor() }
    single { BatteryInfo() }
}
