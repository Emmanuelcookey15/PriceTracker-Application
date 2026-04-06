package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError

class FeedUiStateMapper {
    fun map(
        connectionStatus: ConnectionStatus,
        isFeedRunning: Boolean,
        lastError: StockFeedError?,
        hasReceivedData: Boolean,
        hasAttemptedConnection: Boolean,
        quotes: List<FeedQuoteUiModel>
    ): FeedUiState {
        return when {
            lastError is StockFeedError.Fatal && quotes.isEmpty() -> FeedUiState.Error(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                error = lastError,
                quotes = emptyList()
            )

            connectionStatus is ConnectionStatus.Reconnecting -> FeedUiState.Reconnecting(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                quotes = quotes,
                message = "Reconnecting to the live feed…",
                error = lastError
            )

            isFeedRunning && !hasReceivedData && connectionStatus is ConnectionStatus.Connecting -> {
                FeedUiState.Loading(
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning
                )
            }

            quotes.isEmpty() && hasAttemptedConnection && connectionStatus is ConnectionStatus.Connected -> {
                FeedUiState.Empty(
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    message = "Connected, but no symbols have been received yet."
                )
            }

            quotes.isEmpty() && !isFeedRunning -> FeedUiState.Disconnected(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                message = "The live feed is stopped."
            )

            lastError != null && quotes.isEmpty() -> FeedUiState.Error(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                error = lastError,
                quotes = emptyList()
            )

            else -> FeedUiState.Content(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                quotes = quotes,
                error = lastError
            )
        }
    }
}
