package com.project.pricetrackerapplication.data.realtime.config

data class RealtimeFeedConfig(
    val socketUrl: String = DEFAULT_SOCKET_URL,
    val initialReconnectDelayMs: Long = DEFAULT_INITIAL_RECONNECT_DELAY_MS,
    val maxReconnectDelayMs: Long = DEFAULT_MAX_RECONNECT_DELAY_MS,
    val maxReconnectAttempts: Int = DEFAULT_MAX_RECONNECT_ATTEMPTS,
    val feedIntervalMs: Long = DEFAULT_FEED_INTERVAL_MS
) {
    companion object {
        private const val DEFAULT_SOCKET_URL = "wss://ws.postman-echo.com/raw"
        private const val DEFAULT_INITIAL_RECONNECT_DELAY_MS = 1_000L
        private const val DEFAULT_MAX_RECONNECT_DELAY_MS = 16_000L
        private const val DEFAULT_MAX_RECONNECT_ATTEMPTS = 5
        private const val DEFAULT_FEED_INTERVAL_MS = 2_000L

        fun debug(): RealtimeFeedConfig = RealtimeFeedConfig()

        fun release(): RealtimeFeedConfig = RealtimeFeedConfig()
    }
}
