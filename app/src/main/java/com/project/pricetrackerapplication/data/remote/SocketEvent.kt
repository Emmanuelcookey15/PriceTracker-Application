package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.domain.model.StockFeedError

sealed interface SocketEvent {
    data class QuoteReceived(
        val update: RealtimeQuoteUpdate
    ) : SocketEvent

    data class MalformedPayloadReceived(
        val error: StockFeedError.MalformedPayload
    ) : SocketEvent

    data class RecoverableFailure(
        val error: StockFeedError.Recoverable
    ) : SocketEvent

    data class FatalFailure(
        val error: StockFeedError.Fatal
    ) : SocketEvent
}
