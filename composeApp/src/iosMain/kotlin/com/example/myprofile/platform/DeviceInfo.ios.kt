package com.example.myprofile.platform

import platform.UIKit.UIDevice
import platform.UIKit.UIUserInterfaceIdiomPad

/**
 * iOS actual implementation of DeviceInfo.
 * Uses UIDevice for device / OS information.
 */
actual class DeviceInfo actual constructor() {

    actual fun getDeviceName(): String =
        UIDevice.currentDevice.name

    actual fun getOsVersion(): String =
        "iOS ${UIDevice.currentDevice.systemVersion}"

    actual fun getAppVersion(): String = "2.0.0"

    actual fun isTablet(): Boolean =
        UIDevice.currentDevice.userInterfaceIdiom == UIUserInterfaceIdiomPad
}
