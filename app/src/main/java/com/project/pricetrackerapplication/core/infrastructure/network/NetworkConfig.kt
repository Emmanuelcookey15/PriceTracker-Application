package com.project.pricetrackerapplication.core.infrastructure.network

import io.ktor.client.plugins.logging.LogLevel

data class NetworkConfig(
    val isLoggingEnabled: Boolean,
    val loggingLevel: LogLevel,
    val connectTimeoutMillis: Long,
    val requestTimeoutMillis: Long,
    val socketTimeoutMillis: Long
) {
    companion object {
        fun debug(): NetworkConfig = NetworkConfig(
            isLoggingEnabled = true,
            loggingLevel = LogLevel.BODY,
            connectTimeoutMillis = DefaultHttpClientProvider.DEFAULT_CONNECT_TIMEOUT_MILLIS,
            requestTimeoutMillis = DefaultHttpClientProvider.DEFAULT_REQUEST_TIMEOUT_MILLIS,
            socketTimeoutMillis = DefaultHttpClientProvider.DEFAULT_SOCKET_TIMEOUT_MILLIS
        )

        fun release(): NetworkConfig = NetworkConfig(
            isLoggingEnabled = false,
            loggingLevel = LogLevel.NONE,
            connectTimeoutMillis = DefaultHttpClientProvider.DEFAULT_CONNECT_TIMEOUT_MILLIS,
            requestTimeoutMillis = DefaultHttpClientProvider.DEFAULT_REQUEST_TIMEOUT_MILLIS,
            socketTimeoutMillis = DefaultHttpClientProvider.DEFAULT_SOCKET_TIMEOUT_MILLIS
        )
    }
}
