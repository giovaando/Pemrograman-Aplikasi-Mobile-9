package com.example.myprofile.platform

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.net.InetAddress

/**
 * JVM (Desktop) actual implementation of NetworkMonitor.
 */
actual class NetworkMonitor actual constructor() {
    private val _connectivity = MutableStateFlow(true)
    actual fun isConnected(): Boolean = try {
        InetAddress.getByName("8.8.8.8").isReachable(1000)
    } catch (e: Exception) { false }
    actual fun observeConnectivity(): Flow<Boolean> = _connectivity
}
