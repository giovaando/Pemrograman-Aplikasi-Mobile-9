package com.example.myprofile.platform

/**
 * JVM (Desktop) actual implementation of DeviceInfo.
 */
actual class DeviceInfo actual constructor() {
    actual fun getDeviceName(): String = System.getProperty("os.name") ?: "Desktop"
    actual fun getOsVersion(): String = "JVM ${System.getProperty("os.version")}"
    actual fun getAppVersion(): String = "2.0.0"
    actual fun isTablet(): Boolean = false
}
