package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.StockQuote

class SymbolDetailsUiStateMapper {
    fun map(
        symbol: String,
        quote: StockQuote?,
        fallbackDescription: String
    ): SymbolDetailsUiState {
        return if (quote == null) {
            SymbolDetailsUiState(
                symbol = symbol,
                currentPrice = "--",
                description = fallbackDescription
            )
        } else {
            SymbolDetailsUiState(
                symbol = quote.symbol.ticker,
                currentPrice = "$${quote.currentPrice}",
                priceDirection = quote.direction,
                description = quote.description
            )
        }
    }
}
