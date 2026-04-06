package com.project.pricetrackerapplication.presentation.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.ui.theme.PriceTrackerApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FeedScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feed_screen_renders_stock_rows() {
        composeRule.setContent {
            PriceTrackerApplicationTheme {
                FeedScreen(
                    uiState = FeedUiState.Content(
                        connectionStatus = ConnectionStatus.Connected,
                        isFeedRunning = true,
                        quotes = sampleQuotes(),
                        error = null
                    ),
                    onToggleFeed = {},
                    onStockClick = {}
                )
            }
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeRule.onNodeWithText("MSFT").assertIsDisplayed()
    }

    @Test
    fun clicking_a_row_triggers_navigation_callback() {
        var clickedSymbol = ""

        composeRule.setContent {
            PriceTrackerApplicationTheme {
                FeedScreen(
                    uiState = FeedUiState.Content(
                        connectionStatus = ConnectionStatus.Connected,
                        isFeedRunning = true,
                        quotes = sampleQuotes(),
                        error = null
                    ),
                    onToggleFeed = {},
                    onStockClick = { clickedSymbol = it }
                )
            }
        }

        composeRule.onNodeWithText("AAPL").performClick()

        assertEquals("AAPL", clickedSymbol)
    }

    private fun sampleQuotes(): List<FeedQuoteUiModel> = listOf(
        FeedQuoteUiModel(
            symbol = "AAPL",
            currentPrice = "210.15",
            direction = PriceDirection.UP,
            flashDirection = PriceDirection.UP
        ),
        FeedQuoteUiModel(
            symbol = "MSFT",
            currentPrice = "412.42",
            direction = PriceDirection.DOWN,
            flashDirection = PriceDirection.DOWN
        )
    )
}
