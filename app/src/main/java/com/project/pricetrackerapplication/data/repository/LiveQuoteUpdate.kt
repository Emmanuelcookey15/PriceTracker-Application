package com.project.pricetrackerapplication.data.repository

data class LiveQuoteUpdate(
    val symbol: String,
    val price: Double,
    val timestamp: Long,
    val description: String? = null
)
