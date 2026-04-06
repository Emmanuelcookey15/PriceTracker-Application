package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.PriceDirection

data class SymbolDetailsContentState(
    val symbol: String,
    val quote: SymbolDetailsQuoteUiModel?
)

data class SymbolDetailsQuoteUiModel(
    val symbol: String,
    val currentPrice: String,
    val priceDirection: PriceDirection,
    val description: String
)
