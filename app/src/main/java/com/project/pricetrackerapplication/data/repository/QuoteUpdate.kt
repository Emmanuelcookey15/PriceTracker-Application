package com.project.pricetrackerapplication.data.repository

data class QuoteUpdate(
    val symbol: String,
    val price: Double,
    val timestamp: Long
)
