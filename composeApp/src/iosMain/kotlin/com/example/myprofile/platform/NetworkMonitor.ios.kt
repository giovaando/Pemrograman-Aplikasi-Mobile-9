package com.example.myprofile.platform

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * iOS actual implementation of NetworkMonitor.
 * Stub implementation — returns connected=true by default.
 * Full implementation would use Network framework's NWPathMonitor.
 */
actual class NetworkMonitor actual constructor() {

    private val _connectivity = MutableStateFlow(true)

    actual fun isConnected(): Boolean = true

    actual fun observeConnectivity(): Flow<Boolean> = _connectivity
}
