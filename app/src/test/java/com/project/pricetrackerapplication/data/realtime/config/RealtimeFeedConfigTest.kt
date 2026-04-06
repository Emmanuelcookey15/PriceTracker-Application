package com.project.pricetrackerapplication.data.realtime.config

import org.junit.Assert.assertEquals
import org.junit.Test

class RealtimeFeedConfigTest {

    @Test
    fun debug_config_uses_expected_defaults() {
        val config = RealtimeFeedConfig.debug()

        assertEquals("wss://ws.postman-echo.com/raw", config.socketUrl)
        assertEquals(1_000L, config.initialReconnectDelayMs)
        assertEquals(16_000L, config.maxReconnectDelayMs)
        assertEquals(5, config.maxReconnectAttempts)
        assertEquals(2_000L, config.feedIntervalMs)
    }

    @Test
    fun release_config_matches_current_realtime_defaults() {
        val config = RealtimeFeedConfig.release()

        assertEquals("wss://ws.postman-echo.com/raw", config.socketUrl)
        assertEquals(1_000L, config.initialReconnectDelayMs)
        assertEquals(16_000L, config.maxReconnectDelayMs)
        assertEquals(5, config.maxReconnectAttempts)
        assertEquals(2_000L, config.feedIntervalMs)
    }
}
