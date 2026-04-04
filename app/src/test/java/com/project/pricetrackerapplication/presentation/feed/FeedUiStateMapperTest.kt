package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.testutil.stockQuote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedUiStateMapperTest {

    @Test
    fun maps_feed_inputs_without_losing_state() {
        val quotes = listOf(stockQuote(symbol = "NVDA"))

        val result = FeedUiStateMapper().map(
            connectionStatus = ConnectionStatus.Connected,
            isFeedRunning = true,
            lastError = null,
            hasReceivedData = true,
            hasAttemptedConnection = true,
            quotes = quotes,
            flashDirections = mapOf("NVDA" to PriceDirection.UP)
        )

        assertTrue(result is FeedUiState.Content)
        result as FeedUiState.Content
        assertEquals(ConnectionStatus.Connected, result.connectionStatus)
        assertEquals(true, result.isFeedRunning)
        assertEquals("NVDA", result.quotes.single().symbol)
        assertEquals(PriceDirection.UP, result.quotes.single().flashDirection)
    }
}
