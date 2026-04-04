package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockFeedError

sealed interface FeedUiState {
    val connectionStatus: ConnectionStatus
    val isFeedRunning: Boolean

    data class Loading(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean
    ) : FeedUiState

    data class Empty(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val message: String
    ) : FeedUiState

    data class Disconnected(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val message: String
    ) : FeedUiState

    data class Reconnecting(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val quotes: List<FeedQuoteUiModel>,
        val message: String,
        val error: StockFeedError?
    ) : FeedUiState

    data class Error(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val error: StockFeedError,
        val quotes: List<FeedQuoteUiModel>
    ) : FeedUiState

    data class Content(
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val quotes: List<FeedQuoteUiModel>,
        val error: StockFeedError?
    ) : FeedUiState
}

data class FeedQuoteUiModel(
    val symbol: String,
    val currentPrice: String,
    val direction: PriceDirection,
    val flashDirection: PriceDirection?
)
