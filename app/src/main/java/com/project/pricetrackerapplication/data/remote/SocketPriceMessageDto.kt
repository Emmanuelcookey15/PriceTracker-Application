package com.project.pricetrackerapplication.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class SocketPriceMessageDto(
    val symbol: String,
    val price: Double,
    val timestamp: Long,
    val description: String? = null
)
