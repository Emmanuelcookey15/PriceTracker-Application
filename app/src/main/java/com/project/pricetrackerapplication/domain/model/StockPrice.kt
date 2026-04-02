package com.project.pricetrackerapplication.domain.model

data class StockPrice(
    val symbol: String,
    val price: Double,
    val changePercent: Double
)
