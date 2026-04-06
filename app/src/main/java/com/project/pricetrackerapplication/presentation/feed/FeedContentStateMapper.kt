package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote

class FeedContentStateMapper {
    fun map(
        quotes: List<StockQuote>,
        flashDirections: Map<String, PriceDirection?>
    ): FeedContentState {
        return FeedContentState(
            quotes = quotes
                .sortedByDescending { it.currentPrice }
                .map { quote ->
                    FeedQuoteUiModel(
                        symbol = quote.symbol.ticker,
                        currentPrice = quote.currentPrice.toPlainString(),
                        direction = quote.direction,
                        flashDirection = flashDirections[quote.symbol.ticker]
                    )
                }
        )
    }
}
