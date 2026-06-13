package com.example.myprofile

/**
 * Konfigurasi API key — menggunakan expect/actual pattern
 * supaya setiap platform bisa membaca API key dari sumber yang tepat.
 *
 * Android : BuildConfig.GEMINI_API_KEY (dari local.properties)
 * Desktop  : System.getenv("GEMINI_API_KEY")
 * iOS      : Bundle.main.infoDictionary["GEMINI_API_KEY"]
 */
expect object ApiConfig {
    val geminiApiKey: String
}
