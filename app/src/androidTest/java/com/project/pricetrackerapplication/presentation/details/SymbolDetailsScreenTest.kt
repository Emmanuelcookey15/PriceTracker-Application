package com.project.pricetrackerapplication.presentation.details

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.ui.theme.PriceTrackerApplicationTheme
import org.junit.Rule
import org.junit.Test

class SymbolDetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun details_screen_displays_selected_symbol_content() {
        composeRule.setContent {
            PriceTrackerApplicationTheme {
                SymbolDetailsScreen(
                    uiState = SymbolDetailsUiState.Content(
                        symbol = "AAPL",
                        connectionStatus = ConnectionStatus.Connected,
                        isFeedRunning = true,
                        currentPrice = "$210.15",
                        priceDirection = PriceDirection.UP,
                        description = "Apple Inc.",
                        error = null
                    )
                )
            }
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeRule.onNodeWithText("Apple Inc.").assertIsDisplayed()
    }

    @Test
    fun disconnected_state_still_displays_selected_symbol() {
        composeRule.setContent {
            PriceTrackerApplicationTheme {
                SymbolDetailsScreen(
                    uiState = SymbolDetailsUiState.Disconnected(
                        symbol = "AAPL",
                        connectionStatus = ConnectionStatus.Disconnected,
                        isFeedRunning = false,
                        message = "Start the live feed to load stock details."
                    )
                )
            }
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeRule.onNodeWithText("Start the live feed to load stock details.").assertIsDisplayed()
    }
}
