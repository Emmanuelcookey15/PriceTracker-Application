package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.presentation.common.generatedSymbolDescription

class FeedUiStateMapper {
    fun map(
        connectionStatus: ConnectionStatus,
        isFeedRunning: Boolean,
        lastError: StockFeedError?,
        hasReceivedData: Boolean,
        hasAttemptedConnection: Boolean,
        quotes: List<StockQuote>,
        flashDirections: Map<String, PriceDirection?>
    ): FeedUiState {
        val uiQuotes = quotes
            .sortedByDescending { it.currentPrice }
            .map { quote ->
                FeedQuoteUiModel(
                    symbol = quote.symbol.ticker,
                    currentPrice = quote.currentPrice.toPlainString(),
                    direction = quote.direction,
                    flashDirection = flashDirections[quote.symbol.ticker]
                )
            }

        return when {
            lastError is StockFeedError.Fatal && uiQuotes.isEmpty() -> FeedUiState.Error(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                error = lastError,
                quotes = emptyList()
            )

            connectionStatus is ConnectionStatus.Reconnecting -> FeedUiState.Reconnecting(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                quotes = uiQuotes,
                message = "Reconnecting to the live feed…",
                error = lastError
            )

            isFeedRunning && !hasReceivedData && connectionStatus is ConnectionStatus.Connecting -> {
                FeedUiState.Loading(
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning
                )
            }

            uiQuotes.isEmpty() && hasAttemptedConnection && connectionStatus is ConnectionStatus.Connected -> {
                FeedUiState.Empty(
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    message = "Connected, but no symbols have been received yet."
                )
            }

            uiQuotes.isEmpty() && !isFeedRunning -> FeedUiState.Disconnected(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                message = "The live feed is stopped."
            )

            lastError != null && uiQuotes.isEmpty() -> FeedUiState.Error(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                error = lastError,
                quotes = emptyList()
            )

            else -> FeedUiState.Content(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                quotes = uiQuotes,
                error = lastError
            )
        }
    }
}
