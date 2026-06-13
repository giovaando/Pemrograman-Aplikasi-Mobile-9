package com.example.myprofile.platform

/**
 * JVM (Desktop) actual implementation of BatteryInfo.
 * Desktops typically don't expose battery API; returns stub values.
 */
actual class BatteryInfo actual constructor() {
    actual fun getBatteryLevel(): Int = -1
    actual fun isCharging(): Boolean = false
}
