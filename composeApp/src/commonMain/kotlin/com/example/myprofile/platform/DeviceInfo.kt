package com.example.myprofile.platform

/**
 * Platform-specific device information.
 * Declared as expect in commonMain; each platform provides its own actual.
 */
expect class DeviceInfo() {
    fun getDeviceName(): String
    fun getOsVersion(): String
    fun getAppVersion(): String
    fun isTablet(): Boolean
}
