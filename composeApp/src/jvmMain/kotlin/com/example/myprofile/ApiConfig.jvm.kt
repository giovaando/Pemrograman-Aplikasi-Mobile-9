package com.example.myprofile

/**
 * Desktop: baca dari environment variable.
 * Jalankan dengan: GEMINI_API_KEY=AIza... ./gradlew run
 */
actual object ApiConfig {
    actual val geminiApiKey: String
        get() = System.getenv("GEMINI_API_KEY") ?: ""
}
