package com.example.myprofile

/**
 * Android: baca dari BuildConfig yang di-generate dari local.properties.
 *
 * local.properties:
 *   GEMINI_API_KEY=AIza....
 *
 * build.gradle.kts (di dalam android { defaultConfig { ... } }):
 *   val localProps = rootProject.file("local.properties")
 *   val properties = java.util.Properties()
 *   if (localProps.exists()) properties.load(localProps.inputStream())
 *   buildConfigField("String", "GEMINI_API_KEY",
 *       "\"${properties.getProperty("GEMINI_API_KEY", "")}\"")
 */
actual object ApiConfig {
    actual val geminiApiKey: String
        get() = BuildConfig.GEMINI_API_KEY
}
