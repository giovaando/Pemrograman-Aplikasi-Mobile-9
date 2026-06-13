package com.example.myprofile.platform

import platform.UIKit.UIDevice
import platform.UIKit.UIDeviceBatteryStateCharging
import platform.UIKit.UIDeviceBatteryStateFull

/**
 * iOS actual implementation of BatteryInfo (BONUS feature).
 * Uses UIDevice to read battery level and charging state.
 */
actual class BatteryInfo actual constructor() {

    init {
        // Enable battery monitoring so batteryLevel returns accurate values
        UIDevice.currentDevice.batteryMonitoringEnabled = true
    }

    actual fun getBatteryLevel(): Int {
        val level = UIDevice.currentDevice.batteryLevel
        return if (level < 0f) -1 else (level * 100).toInt()
    }

    actual fun isCharging(): Boolean {
        val state = UIDevice.currentDevice.batteryState
        return state == UIDeviceBatteryStateCharging || state == UIDeviceBatteryStateFull
    }
}
