package com.example.myprofile

import platform.Foundation.NSBundle

/**
 * iOS: baca dari Info.plist.
 * Tambahkan ke Info.plist:
 *   <key>GEMINI_API_KEY</key>
 *   <string>$(GEMINI_API_KEY)</string>
 */
actual object ApiConfig {
    actual val geminiApiKey: String
        get() = NSBundle.mainBundle.infoDictionary
            ?.get("GEMINI_API_KEY") as? String ?: ""
}
