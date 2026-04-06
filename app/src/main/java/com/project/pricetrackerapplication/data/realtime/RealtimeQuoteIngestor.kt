package com.project.pricetrackerapplication.data.realtime

import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketEvent
import com.project.pricetrackerapplication.domain.model.StockFeedError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest

class RealtimeQuoteIngestor(
    private val priceWebSocketClient: PriceWebSocketClient,
    private val quoteLocalStore: QuoteLocalStore
) {
    private val _lastError = MutableStateFlow<StockFeedError?>(null)
    val lastError = _lastError.asStateFlow()

    private val _hasReceivedData = MutableStateFlow(false)
    val hasReceivedData = _hasReceivedData.asStateFlow()

    private val _fatalFailures = MutableSharedFlow<StockFeedError.Fatal>(extraBufferCapacity = 1)
    val fatalFailures = _fatalFailures.asSharedFlow()

    suspend fun collectEvents() {
        priceWebSocketClient.events.collectLatest { event ->
            when (event) {
                is SocketEvent.QuoteReceived -> {
                    quoteLocalStore.upsertRealtimeQuote(event.update)
                    _hasReceivedData.value = true
                    _lastError.value = null
                }

                is SocketEvent.MalformedPayloadReceived -> {
                    _lastError.value = event.error
                }

                is SocketEvent.RecoverableFailure -> {
                    _lastError.value = event.error
                }

                is SocketEvent.FatalFailure -> {
                    _lastError.value = event.error
                    _fatalFailures.emit(event.error)
                }
            }
        }
    }

    fun reset() {
        _lastError.value = null
        _hasReceivedData.value = false
    }

    fun clearLastError() {
        _lastError.value = null
    }
}
