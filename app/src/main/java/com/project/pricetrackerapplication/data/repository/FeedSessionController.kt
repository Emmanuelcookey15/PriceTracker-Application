package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.QuoteSimulator
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FeedSessionController(
    private val scope: CoroutineScope,
    private val priceWebSocketClient: PriceWebSocketClient,
    private val quoteSimulator: QuoteSimulator,
    private val quoteStore: QuoteStore
) : AppShutdownable {

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isFeedRunning = MutableStateFlow(false)
    val isFeedRunning: StateFlow<Boolean> = _isFeedRunning.asStateFlow()

    private var feedJob: Job? = null
    private var incomingMessagesJob: Job? = null
    private var connectionStatusJob: Job? = null

    init {
        observeConnectionStatus()
        observeIncomingMessages()
    }

    suspend fun startFeed() {
        if (feedJob?.isActive == true) return

        priceWebSocketClient.connect()

        if (priceWebSocketClient.connectionStatus.value != ConnectionStatus.CONNECTED) {
            _isFeedRunning.value = false
            return
        }

        feedJob = scope.launch {
            quoteStore.ensureSeeded()
            _isFeedRunning.value = true
            while (true) {
                quoteStore.currentQuotes().forEach { quote ->
                    priceWebSocketClient.send(quote.toQuoteUpdate())
                }
                delay(FEED_INTERVAL_MS)
            }
        }.also { job ->
            job.invokeOnCompletion {
                _isFeedRunning.value = false
            }
        }
    }

    suspend fun stopFeed() {
        _isFeedRunning.value = false
        feedJob?.cancelAndJoin()
        feedJob = null
        priceWebSocketClient.disconnect()
    }

    override suspend fun shutdown() {
        stopFeed()
        incomingMessagesJob?.cancelAndJoin()
        incomingMessagesJob = null
        connectionStatusJob?.cancelAndJoin()
        connectionStatusJob = null
        priceWebSocketClient.shutdown()
        scope.cancel()
    }

    private fun observeConnectionStatus() {
        if (connectionStatusJob?.isActive == true) return

        connectionStatusJob = scope.launch {
            priceWebSocketClient.connectionStatus.collectLatest { status ->
                _connectionStatus.value = status
                if (status != ConnectionStatus.CONNECTED && feedJob?.isActive == true) {
                    feedJob?.cancel()
                    feedJob = null
                }
                if (status == ConnectionStatus.ERROR || status == ConnectionStatus.DISCONNECTED) {
                    _isFeedRunning.value = false
                }
            }
        }
    }

    private fun observeIncomingMessages() {
        if (incomingMessagesJob?.isActive == true) return

        incomingMessagesJob = scope.launch {
            priceWebSocketClient.incomingMessages.collectLatest { message ->
                quoteStore.applySocketUpdate(message)
            }
        }
    }

    private fun StockQuote.toQuoteUpdate(): QuoteUpdate = QuoteUpdate(
        symbol = symbol.ticker,
        price = quoteSimulator.nextPrice(currentPrice).toDouble(),
        timestamp = System.currentTimeMillis()
    )

    private companion object {
        const val FEED_INTERVAL_MS = 2_000L
    }
}
