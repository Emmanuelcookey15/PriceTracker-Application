package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.testutil.stockQuote
import org.junit.Assert.assertEquals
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
            fallbackDescription = "Fallback"
        )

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
            fallbackDescription = "Tesla, Inc."
        )

        assertEquals("TSLA", result.symbol)
        assertEquals("--", result.currentPrice)
        assertEquals("Tesla, Inc.", result.description)
    }
}
