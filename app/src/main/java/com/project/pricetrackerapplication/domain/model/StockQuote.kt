package com.project.pricetrackerapplication.domain.model

import java.math.BigDecimal

data class StockQuote(
    val symbol: StockSymbol,
    val currentPrice: BigDecimal,
    val previousPrice: BigDecimal,
    val direction: PriceDirection,
    val description: String,
    val flashDirection: PriceDirection? = null
)
