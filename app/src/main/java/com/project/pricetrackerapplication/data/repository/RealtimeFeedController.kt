package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.core.lifecycle.AppShutdownable
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketEvent
import com.project.pricetrackerapplication.data.remote.SocketPriceMessageDto
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

class RealtimeFeedController(
    private val scope: CoroutineScope,
    private val priceWebSocketClient: PriceWebSocketClient,
    private val quoteLocalDataSource: QuoteLocalDataSource,
    private val json: Json
) : AppShutdownable {

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isFeedRunning = MutableStateFlow(false)
    val isFeedRunning: StateFlow<Boolean> = _isFeedRunning.asStateFlow()

    private val _lastError = MutableStateFlow<StockFeedError?>(null)
    val lastError: StateFlow<StockFeedError?> = _lastError.asStateFlow()

    private val _hasAttemptedConnection = MutableStateFlow(false)
    val hasAttemptedConnection: StateFlow<Boolean> = _hasAttemptedConnection.asStateFlow()

    private val _hasReceivedData = MutableStateFlow(false)
    val hasReceivedData: StateFlow<Boolean> = _hasReceivedData.asStateFlow()

    private val generatedPrices = mutableMapOf<String, Double>()

    private var feedJob: Job? = null
    private var socketEventsJob: Job? = null
    private var connectionStatusJob: Job? = null

    init {
        observeConnectionStatus()
        observeSocketEvents()
    }

    suspend fun startFeed() {
        if (_isFeedRunning.value || feedJob?.isActive == true) return

        _hasAttemptedConnection.value = true
        _lastError.value = null
        _hasReceivedData.value = false
        _isFeedRunning.value = true
        generatedPrices.clear()
        quoteLocalDataSource.clear()
        priceWebSocketClient.connect()

        feedJob = scope.launch {
            while (isActive && _isFeedRunning.value) {
                if (_connectionStatus.value is ConnectionStatus.Connected) {
                    trackedSymbols.forEach { symbol ->
                        val update = LiveQuoteUpdate(
                            symbol = symbol,
                            price = nextPrice(symbol),
                            timestamp = System.currentTimeMillis()
                        )
                        val payload = json.encodeToString(
                            SocketPriceMessageDto(
                                symbol = update.symbol,
                                price = update.price,
                                timestamp = update.timestamp,
                                description = null
                            )
                        )
                        priceWebSocketClient.send(payload)
                    }
                }

                delay(FEED_INTERVAL_MS)
            }
        }
    }

    suspend fun stopFeed() {
        _isFeedRunning.value = false
        feedJob?.cancelAndJoin()
        feedJob = null
        _connectionStatus.value = ConnectionStatus.Disconnected
        _lastError.value = null
        priceWebSocketClient.disconnect()
    }

    override suspend fun shutdown() {
        stopFeed()
        socketEventsJob?.cancelAndJoin()
        socketEventsJob = null
        connectionStatusJob?.cancelAndJoin()
        connectionStatusJob = null
        priceWebSocketClient.shutdown()
    }

    private fun observeConnectionStatus() {
        if (connectionStatusJob?.isActive == true) return

        connectionStatusJob = scope.launch {
            priceWebSocketClient.connectionStatus.collectLatest { status ->
                _connectionStatus.value = status
            }
        }
    }

    private fun observeSocketEvents() {
        if (socketEventsJob?.isActive == true) return

        socketEventsJob = scope.launch {
            priceWebSocketClient.events.collectLatest { event ->
                when (event) {
                    is SocketEvent.QuoteReceived -> {
                        quoteLocalDataSource.upsertLiveQuote(event.update)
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
                        _isFeedRunning.value = false
                        feedJob?.cancel()
                        feedJob = null
                    }
                }
            }
        }
    }

    private fun nextPrice(symbol: String): Double {
        val previousPrice = generatedPrices[symbol] ?: Random.nextDouble(
            from = INITIAL_PRICE_MIN,
            until = INITIAL_PRICE_MAX
        )
        val delta = Random.nextDouble(
            from = PRICE_DELTA_MIN,
            until = PRICE_DELTA_MAX
        )
        val nextPrice = (previousPrice + delta).coerceAtLeast(MIN_PRICE)
        val roundedPrice = BigDecimal.valueOf(nextPrice)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

        generatedPrices[symbol] = roundedPrice
        return roundedPrice
    }

    private companion object {
        const val FEED_INTERVAL_MS = 2_000L
        const val INITIAL_PRICE_MIN = 100.0
        const val INITIAL_PRICE_MAX = 900.0
        const val PRICE_DELTA_MIN = -12.0
        const val PRICE_DELTA_MAX = 12.0
        const val MIN_PRICE = 1.0
    }
}
