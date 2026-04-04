package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.presentation.common.generatedSymbolDescription
import com.project.pricetrackerapplication.testutil.stockQuote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDetailsUiStateMapperTest {

    @Test
    fun maps_quote_to_details_ui_state() {
        val result = SymbolDetailsUiStateMapper().map(
            symbol = "AAPL",
            quote = stockQuote(
                symbol = "AAPL",
                currentPrice = "189.15",
                previousPrice = "188.00",
                direction = PriceDirection.UP,
                description = "Apple Inc."
            ),
            connectionStatus = ConnectionStatus.Connected,
            isFeedRunning = true,
            lastError = null,
            hasReceivedData = true,
            hasAttemptedConnection = true
        )

        assertTrue(result is SymbolDetailsUiState.Content)
        result as SymbolDetailsUiState.Content
        assertEquals("AAPL", result.symbol)
        assertEquals("$189.15", result.currentPrice)
        assertEquals(PriceDirection.UP, result.priceDirection)
        assertEquals("Apple Inc.", result.description)
    }

    @Test
    fun maps_missing_quote_to_fallback_state() {
        val result = SymbolDetailsUiStateMapper().map(
            symbol = "TSLA",
            quote = null,
            connectionStatus = ConnectionStatus.Connected,
            isFeedRunning = true,
            lastError = null,
            hasReceivedData = true,
            hasAttemptedConnection = true
        )

        assertTrue(result is SymbolDetailsUiState.Empty)
        result as SymbolDetailsUiState.Empty
        assertEquals("TSLA", result.symbol)
    }

    @Test
    fun maps_missing_quote_description_to_generated_fallback_description() {
        val result = SymbolDetailsUiStateMapper().map(
            symbol = "AAPL",
            quote = stockQuote(
                symbol = "AAPL",
                currentPrice = "189.15",
                previousPrice = "188.00",
                direction = PriceDirection.UP,
                description = null
            ),
            connectionStatus = ConnectionStatus.Connected,
            isFeedRunning = true,
            lastError = null,
            hasReceivedData = true,
            hasAttemptedConnection = true
        )

        assertTrue(result is SymbolDetailsUiState.Content)
        result as SymbolDetailsUiState.Content
        assertEquals(generatedSymbolDescription("AAPL"), result.description)
    }
}
