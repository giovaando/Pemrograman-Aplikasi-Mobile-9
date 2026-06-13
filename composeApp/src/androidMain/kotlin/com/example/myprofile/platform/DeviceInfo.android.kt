package com.example.myprofile.platform

import android.content.res.Resources
import android.os.Build
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Android actual implementation of DeviceInfo.
 * Uses android.os.Build constants for device / OS details.
 */
actual class DeviceInfo actual constructor() {

    actual fun getDeviceName(): String =
        "${Build.MANUFACTURER} ${Build.MODEL}"

    actual fun getOsVersion(): String =
        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    actual fun getAppVersion(): String = "2.0.0"

    actual fun isTablet(): Boolean {
        val metrics = Resources.getSystem().displayMetrics
        val widthInches  = metrics.widthPixels  / metrics.xdpi
        val heightInches = metrics.heightPixels / metrics.ydpi
        val diagonalInches = sqrt(widthInches.pow(2) + heightInches.pow(2))
        return diagonalInches >= 7.0
    }
}
