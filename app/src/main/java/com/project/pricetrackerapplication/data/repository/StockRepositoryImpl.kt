package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.PriceGenerator
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.data.local.StockSeedDataProvider
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketPriceMessage
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import com.project.pricetrackerapplication.domain.repository.StockRepository
import java.math.BigDecimal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class StockRepositoryImpl(
    private val externalScope: CoroutineScope,
    private val stockDescriptionProvider: StockDescriptionProvider,
    private val priceGenerator: PriceGenerator,
    private val priceWebSocketClient: PriceWebSocketClient,
) : StockRepository {

    private val _quotes = MutableStateFlow(createInitialQuotes())
    override val quotes: StateFlow<List<StockQuote>> = _quotes.asStateFlow()

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isFeedRunning = MutableStateFlow(false)
    override val isFeedRunning: StateFlow<Boolean> = _isFeedRunning.asStateFlow()

    private var feedJob: Job? = null
    private var incomingMessagesJob: Job? = null
    private var connectionStatusJob: Job? = null
    private val flashResetJobs = mutableMapOf<String, Job>()

    init {
        observeConnectionStatus()
        observeIncomingMessages()
    }

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        return quotes.map { stockQuotes ->
            stockQuotes.firstOrNull { quote ->
                quote.symbol.ticker.equals(symbol, ignoreCase = true)
            }
        }
    }

    override suspend fun startFeed() {
        if (feedJob?.isActive == true) return

        priceWebSocketClient.connect()
        _isFeedRunning.value = true

        feedJob = externalScope.launch {
            while (true) {
                quotes.value.forEach { quote ->
                    priceWebSocketClient.send(
                        SocketPriceMessage(
                            symbol = quote.symbol.ticker,
                            price = priceGenerator.nextPrice(quote.currentPrice).toDouble(),
                            timestamp = System.currentTimeMillis()
                        )
                    )
                }

                delay(FEED_INTERVAL_MS)
            }
        }
    }

    override suspend fun stopFeed() {
        _isFeedRunning.value = false

        feedJob?.cancelAndJoin()
        feedJob = null
        flashResetJobs.values.forEach { job -> job.cancel() }
        flashResetJobs.clear()

        priceWebSocketClient.disconnect()
    }

    private fun observeConnectionStatus() {
        if (connectionStatusJob?.isActive == true) return

        connectionStatusJob = externalScope.launch {
            priceWebSocketClient.connectionStatus.collectLatest { status ->
                _connectionStatus.value = status
            }
        }
    }

    private fun observeIncomingMessages() {
        if (incomingMessagesJob?.isActive == true) return

        incomingMessagesJob = externalScope.launch {
            priceWebSocketClient.incomingMessages.collectLatest { message ->
                updateQuote(message)
            }
        }
    }

    private fun updateQuote(message: SocketPriceMessage) {
        val updatedPrice = BigDecimal.valueOf(message.price)
        var updatedFlashDirection: PriceDirection? = null
        _quotes.value = _quotes.value
            .map { quote ->
                if (!quote.symbol.ticker.equals(message.symbol, ignoreCase = true)) {
                    quote
                } else {
                    updatedFlashDirection = flashDirection(
                        currentPrice = updatedPrice,
                        previousPrice = quote.currentPrice
                    )
                    quote.copy(
                        currentPrice = updatedPrice,
                        previousPrice = quote.currentPrice,
                        direction = priceDirection(
                            currentPrice = updatedPrice,
                            previousPrice = quote.currentPrice
                        ),
                        description = stockDescriptionProvider.getDescription(message.symbol),
                        flashDirection = updatedFlashDirection
                    )
                }
            }
            .sortedByDescending { it.currentPrice }

        if (updatedFlashDirection != null) {
            scheduleFlashReset(message.symbol)
        }
    }

    private fun scheduleFlashReset(symbol: String) {
        flashResetJobs.remove(symbol)?.cancel()
        flashResetJobs[symbol] = externalScope.launch {
            delay(FLASH_DURATION_MS)
            clearFlashDirection(symbol)
            flashResetJobs.remove(symbol)
        }
    }

    private fun clearFlashDirection(symbol: String) {
        _quotes.value = _quotes.value.map { quote ->
            if (quote.symbol.ticker.equals(symbol, ignoreCase = true)) {
                quote.copy(flashDirection = null)
            } else {
                quote
            }
        }
    }

    private fun createInitialQuotes(): List<StockQuote> {
        return StockSeedDataProvider.symbols
            .map { stockSymbol ->
                val initialPrice = priceGenerator.initialPrice()
                StockQuote(
                    symbol = StockSymbol(
                        ticker = stockSymbol.ticker,
                        description = stockSymbol.description
                    ),
                    currentPrice = initialPrice,
                    previousPrice = initialPrice,
                    direction = PriceDirection.UNCHANGED,
                    description = stockDescriptionProvider.getDescription(stockSymbol.ticker),
                    flashDirection = null
                )
            }
            .sortedByDescending { it.currentPrice }
    }

    private fun priceDirection(
        currentPrice: BigDecimal,
        previousPrice: BigDecimal
    ): PriceDirection = when {
        currentPrice > previousPrice -> PriceDirection.UP
        currentPrice < previousPrice -> PriceDirection.DOWN
        else -> PriceDirection.UNCHANGED
    }

    private fun flashDirection(
        currentPrice: BigDecimal,
        previousPrice: BigDecimal
    ): PriceDirection? = when {
        currentPrice > previousPrice -> PriceDirection.UP
        currentPrice < previousPrice -> PriceDirection.DOWN
        else -> null
    }

    private companion object {
        const val FEED_INTERVAL_MS = 2_000L
        const val FLASH_DURATION_MS = 1_000L
    }
}
