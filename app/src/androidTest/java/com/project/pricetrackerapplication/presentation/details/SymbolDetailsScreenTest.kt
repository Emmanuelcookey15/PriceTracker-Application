package com.project.pricetrackerapplication.presentation.details

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.project.pricetrackerapplication.domain.model.PriceDirection
import org.junit.Rule
import org.junit.Test

class SymbolDetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun details_screen_displays_selected_symbol() {
        composeRule.setContent {
            SymbolDetailsScreen(
                uiState = SymbolDetailsUiState(
                    symbol = "AAPL",
                    currentPrice = "$210.15",
                    priceDirection = PriceDirection.UP,
                    description = "Apple Inc."
                )
            )
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
        composeRule.onNodeWithText("Apple Inc.").assertIsDisplayed()
    }
}
