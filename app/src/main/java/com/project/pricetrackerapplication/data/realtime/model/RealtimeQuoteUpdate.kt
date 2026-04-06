package com.project.pricetrackerapplication.data.realtime.model

data class RealtimeQuoteUpdate(
    val symbol: String,
    val price: Double,
    val timestamp: Long,
    val description: String? = null
)
