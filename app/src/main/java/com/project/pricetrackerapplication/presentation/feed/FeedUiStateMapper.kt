package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote

class FeedUiStateMapper {
    fun map(
        connectionStatus: ConnectionStatus,
        isFeedRunning: Boolean,
        quotes: List<StockQuote>,
        flashDirections: Map<String, PriceDirection?>
    ): FeedUiState {
        return FeedUiState(
            quotes = quotes
                .sortedByDescending { it.currentPrice }
                .map { quote ->
                    quote.copy(
                        flashDirection = flashDirections[quote.symbol.ticker]
                    )
                },
            connectionStatus = connectionStatus,
            isFeedRunning = isFeedRunning
        )
    }
}
