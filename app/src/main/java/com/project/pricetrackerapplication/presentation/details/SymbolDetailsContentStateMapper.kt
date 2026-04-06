package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.presentation.common.generatedSymbolDescription

class SymbolDetailsContentStateMapper {
    fun map(
        symbol: String,
        quote: StockQuote?
    ): SymbolDetailsContentState {
        return SymbolDetailsContentState(
            symbol = symbol,
            quote = quote?.let { stockQuote ->
                SymbolDetailsQuoteUiModel(
                    symbol = stockQuote.symbol.ticker,
                    currentPrice = "$${stockQuote.currentPrice}",
                    priceDirection = stockQuote.direction,
                    description = stockQuote.description
                        ?.takeIf { it.isNotBlank() }
                        ?: generatedSymbolDescription(stockQuote.symbol.ticker)
                )
            }
        )
    }

    fun initial(symbol: String): SymbolDetailsContentState {
        return SymbolDetailsContentState(
            symbol = symbol,
            quote = null
        )
    }
}
