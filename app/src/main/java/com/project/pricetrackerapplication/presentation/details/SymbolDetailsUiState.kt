package com.project.pricetrackerapplication.presentation.details

import com.project.pricetrackerapplication.domain.model.PriceDirection

data class SymbolDetailsUiState(
    val symbol: String = "",
    val currentPrice: String = "--",
    val priceDirection: PriceDirection = PriceDirection.UNCHANGED,
    val description: String = ""
)
