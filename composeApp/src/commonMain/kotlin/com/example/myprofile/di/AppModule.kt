package com.example.myprofile.di

import com.example.myprofile.ai.AIRepository
import com.example.myprofile.ai.GeminiService
import com.example.myprofile.data.NoteRepository
import com.example.myprofile.data.SettingsRepository
import com.example.myprofile.database.DatabaseDriverFactory
import com.example.myprofile.db.NotesDatabase
import com.example.myprofile.platform.BatteryInfo
import com.example.myprofile.platform.DeviceInfo
import com.example.myprofile.platform.NetworkMonitor
import com.example.myprofile.viewmodel.AIViewModel
import com.example.myprofile.viewmodel.NoteViewModel
import com.example.myprofile.viewmodel.ProfileViewModel
import com.example.myprofile.viewmodel.SettingsViewModel
import com.russhwolf.settings.Settings
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import com.example.myprofile.ApiConfig
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Common Koin module — shared across all platforms.
 */
val commonModule = module {

    // ── Database ────────────────────────────────────────────────
    single { NotesDatabase(get<DatabaseDriverFactory>().createDriver()) }

    // ── Settings ────────────────────────────────────────────────
    single { Settings() }
    single { SettingsRepository(get()) }

    // ── Notes Repository ─────────────────────────────────────────
    single { NoteRepository(get()) }

    // ── Ktor HttpClient untuk AI API ─────────────────────────────
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            // Tambahkan ini:
            install(io.ktor.client.plugins.HttpTimeout) {
                requestTimeoutMillis = 30_000  // 30 detik
                connectTimeoutMillis = 10_000  // 10 detik
                socketTimeoutMillis  = 30_000
            }
        }
    }

    // ── AI Layer ─────────────────────────────────────────────────
    // API key dibaca dari ApiConfig (expect/actual per platform)
    single { GeminiService(get(), ApiConfig.geminiApiKey) }
    single { AIRepository(get()) }

    // ── ViewModels ───────────────────────────────────────────────
    viewModelOf(::NoteViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::AIViewModel)
}

/**
 * Platform-specific Koin module.
 * Masing-masing platform menyediakan implementasi actual via expect/actual.
 */
expect val platformModule: org.koin.core.module.Module

/** Aggregated list untuk startKoin(). */
val appModules get() = listOf(commonModule, platformModule)