package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.testutil.stockQuote
import org.junit.Assert.assertEquals
import org.junit.Test

class FeedUiStateMapperTest {

    @Test
    fun maps_feed_inputs_without_losing_state() {
        val quotes = listOf(stockQuote(symbol = "NVDA"))

        val result = FeedUiStateMapper().map(
            connectionStatus = ConnectionStatus.RECONNECTING,
            isFeedRunning = true,
            quotes = quotes,
            flashDirections = emptyMap()
        )

        assertEquals(ConnectionStatus.RECONNECTING, result.connectionStatus)
        assertEquals(true, result.isFeedRunning)
        assertEquals(quotes, result.quotes)
    }
}
