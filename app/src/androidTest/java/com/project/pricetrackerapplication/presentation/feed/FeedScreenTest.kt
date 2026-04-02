package com.project.pricetrackerapplication.presentation.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FeedScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feed_screen_renders_stock_rows() {
        composeRule.setContent {
            FeedScreen(
                uiState = FeedUiState(
                    quotes = sampleQuotes(),
                    connectionStatus = ConnectionStatus.CONNECTED,
                    isFeedRunning = true
                ),
                onToggleFeed = {},
                onStockClick = {}
            )
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeRule.onNodeWithText("MSFT").assertIsDisplayed()
    }

    @Test
    fun clicking_a_row_triggers_navigation_callback() {
        var clickedSymbol = ""

        composeRule.setContent {
            FeedScreen(
                uiState = FeedUiState(
                    quotes = sampleQuotes(),
                    connectionStatus = ConnectionStatus.CONNECTED,
                    isFeedRunning = true
                ),
                onToggleFeed = {},
                onStockClick = { clickedSymbol = it }
            )
        }

        composeRule.onNodeWithText("AAPL").performClick()

        assertEquals("AAPL", clickedSymbol)
    }

    private fun sampleQuotes(): List<StockQuote> = listOf(
        StockQuote(
            symbol = StockSymbol(
                ticker = "AAPL",
                description = "Apple Inc."
            ),
            currentPrice = BigDecimal("210.15"),
            previousPrice = BigDecimal("208.10"),
            direction = PriceDirection.UP,
            description = "Apple Inc.",
            flashDirection = PriceDirection.UP
        ),
        StockQuote(
            symbol = StockSymbol(
                ticker = "MSFT",
                description = "Microsoft Corporation"
            ),
            currentPrice = BigDecimal("412.42"),
            previousPrice = BigDecimal("415.00"),
            direction = PriceDirection.DOWN,
            description = "Microsoft Corporation",
            flashDirection = PriceDirection.DOWN
        )
    )
}
