package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockFeedError

sealed interface SymbolDetailsUiState {
    val symbol: String
    val connectionStatus: ConnectionStatus
    val isFeedRunning: Boolean

    data class Loading(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean
    ) : SymbolDetailsUiState

    data class Empty(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val message: String
    ) : SymbolDetailsUiState

    data class Disconnected(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val message: String
    ) : SymbolDetailsUiState

    data class Reconnecting(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val currentPrice: String,
        val priceDirection: PriceDirection,
        val description: String,
        val error: StockFeedError?
    ) : SymbolDetailsUiState

    data class Error(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val error: StockFeedError
    ) : SymbolDetailsUiState

    data class Content(
        override val symbol: String,
        override val connectionStatus: ConnectionStatus,
        override val isFeedRunning: Boolean,
        val currentPrice: String,
        val priceDirection: PriceDirection,
        val description: String,
        val error: StockFeedError?
    ) : SymbolDetailsUiState
}
