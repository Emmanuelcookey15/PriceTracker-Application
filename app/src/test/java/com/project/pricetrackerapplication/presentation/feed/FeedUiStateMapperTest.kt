package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedUiStateMapperTest {

    @Test
    fun maps_feed_inputs_without_losing_state() {
        val quotes = listOf(
            FeedQuoteUiModel(
                symbol = "NVDA",
                currentPrice = "123.45",
                direction = PriceDirection.UP,
                flashDirection = PriceDirection.UP
            )
        )

        val result = FeedUiStateMapper().map(
            connectionStatus = ConnectionStatus.Connected,
            isFeedRunning = true,
            lastError = null,
            hasReceivedData = true,
            hasAttemptedConnection = true,
            quotes = quotes
        )

        assertTrue(result is FeedUiState.Content)
        result as FeedUiState.Content
        assertEquals(ConnectionStatus.Connected, result.connectionStatus)
        assertEquals(true, result.isFeedRunning)
        assertEquals("NVDA", result.quotes.single().symbol)
        assertEquals(PriceDirection.UP, result.quotes.single().flashDirection)
    }
}
