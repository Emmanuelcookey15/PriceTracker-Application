package com.project.pricetrackerapplication.core.infrastructure.network

import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownable
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets

class DefaultHttpClientProvider(
    private val isLoggingEnabled: Boolean,
    private val loggingLevel: LogLevel,
    private val connectTimeoutMillis: Long,
    private val requestTimeoutMillis: Long,
    private val socketTimeoutMillis: Long
) : HttpClientProvider, AppShutdownable {
    private val client: HttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        HttpClient(OkHttp) {
            install(WebSockets)
            install(HttpTimeout) {
                connectTimeoutMillis = this@DefaultHttpClientProvider.connectTimeoutMillis
                requestTimeoutMillis = this@DefaultHttpClientProvider.requestTimeoutMillis
                socketTimeoutMillis = this@DefaultHttpClientProvider.socketTimeoutMillis
            }
            if (isLoggingEnabled) {
                install(Logging) {
                    level = loggingLevel
                }
            }
        }
    }

    override fun get(): HttpClient = client

    override suspend fun shutdown() {
        client.close()
    }

    companion object {
        const val DEFAULT_CONNECT_TIMEOUT_MILLIS = 15_000L
        const val DEFAULT_REQUEST_TIMEOUT_MILLIS = 15_000L
        const val DEFAULT_SOCKET_TIMEOUT_MILLIS = 15_000L
    }
}
