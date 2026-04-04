package com.project.pricetrackerapplication.domain.model

sealed interface StockFeedError {
    val message: String

    data class Recoverable(
        override val message: String
    ) : StockFeedError

    data class Fatal(
        override val message: String
    ) : StockFeedError

    data class MalformedPayload(
        val rawPayload: String,
        override val message: String
    ) : StockFeedError
}
