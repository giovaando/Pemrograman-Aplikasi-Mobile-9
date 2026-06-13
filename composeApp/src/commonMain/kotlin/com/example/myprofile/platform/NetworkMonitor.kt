package com.example.myprofile.platform

import kotlinx.coroutines.flow.Flow

/**
 * Platform-specific network connectivity monitor.
 * Declared as expect in commonMain; each platform provides its own actual.
 */
expect class NetworkMonitor() {
    fun isConnected(): Boolean
    fun observeConnectivity(): Flow<Boolean>
}
