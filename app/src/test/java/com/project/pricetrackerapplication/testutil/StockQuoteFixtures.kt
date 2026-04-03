package com.project.pricetrackerapplication.testutil

import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import java.math.BigDecimal

fun stockQuote(
    symbol: String = "AAPL",
    currentPrice: String = "123.45",
    previousPrice: String = "120.00",
    direction: PriceDirection = PriceDirection.UP,
    description: String = "Apple Inc.",
    flashDirection: PriceDirection? = null
): StockQuote = StockQuote(
    symbol = StockSymbol(
        ticker = symbol,
        description = description
    ),
    currentPrice = BigDecimal(currentPrice),
    previousPrice = BigDecimal(previousPrice),
    direction = direction,
    description = description,
    flashDirection = flashDirection
)
