package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.presentation.common.generatedSymbolDescription

class SymbolDetailsUiStateMapper {
    fun map(
        symbol: String,
        quote: StockQuote?,
        connectionStatus: ConnectionStatus,
        isFeedRunning: Boolean,
        lastError: StockFeedError?,
        hasReceivedData: Boolean,
        hasAttemptedConnection: Boolean
    ): SymbolDetailsUiState {
        val displaySymbol = quote?.symbol?.ticker ?: symbol
        val description = quote?.description
            ?.takeIf { it.isNotBlank() }
            ?: generatedSymbolDescription(displaySymbol)

        return when {
            quote != null && connectionStatus is ConnectionStatus.Reconnecting -> {
                SymbolDetailsUiState.Reconnecting(
                    symbol = quote.symbol.ticker,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    currentPrice = "$${quote.currentPrice}",
                    priceDirection = quote.direction,
                    description = description,
                    error = lastError
                )
            }

            quote != null -> {
                SymbolDetailsUiState.Content(
                    symbol = quote.symbol.ticker,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    currentPrice = "$${quote.currentPrice}",
                    priceDirection = quote.direction,
                    description = description,
                    error = lastError
                )
            }

            lastError is StockFeedError.Fatal -> {
                SymbolDetailsUiState.Error(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    error = lastError
                )
            }

            isFeedRunning && !hasReceivedData && connectionStatus is ConnectionStatus.Connecting -> {
                SymbolDetailsUiState.Loading(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning
                )
            }

            connectionStatus is ConnectionStatus.Reconnecting -> {
                SymbolDetailsUiState.Reconnecting(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    currentPrice = "--",
                    priceDirection = com.project.pricetrackerapplication.domain.model.PriceDirection.UNCHANGED,
                    description = generatedSymbolDescription(symbol),
                    error = lastError
                )
            }

            !isFeedRunning && !hasAttemptedConnection -> {
                SymbolDetailsUiState.Disconnected(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    message = "Start the live feed to load stock details."
                )
            }

            hasReceivedData -> {
                SymbolDetailsUiState.Empty(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    message = "This symbol has not been received from the live backend yet."
                )
            }

            lastError != null -> {
                SymbolDetailsUiState.Error(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    error = lastError
                )
            }

            else -> {
                SymbolDetailsUiState.Empty(
                    symbol = symbol,
                    connectionStatus = connectionStatus,
                    isFeedRunning = isFeedRunning,
                    message = "No stock data has been received yet."
                )
            }
        }
    }
}
