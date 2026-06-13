package com.example.myprofile.platform

/**
 * Platform-specific battery information.
 * Declared as expect in commonMain; each platform provides its own actual.
 * This is the BONUS feature for Week 8 assignment.
 */
expect class BatteryInfo() {
    /** Returns battery level from 0 to 100, or -1 if unavailable. */
    fun getBatteryLevel(): Int
    fun isCharging(): Boolean
}
