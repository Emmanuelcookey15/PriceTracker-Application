package com.project.pricetrackerapplication.data.remote

data class SocketPriceMessage(
    val symbol: String,
    val price: Double,
    val timestamp: Long
)
