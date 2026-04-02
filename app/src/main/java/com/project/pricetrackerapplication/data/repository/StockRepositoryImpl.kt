package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.remote.StockTickerSocketClient
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import com.project.pricetrackerapplication.domain.repository.StockRepository
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class StockRepositoryImpl(
    private val socketClient: StockTickerSocketClient
) : StockRepository {
    private val _quotes = MutableStateFlow(
        listOf(
            StockQuote(
                symbol = StockSymbol(
                    ticker = "AAPL",
                    description = "Apple Inc."
                ),
                currentPrice = BigDecimal.ZERO,
                previousPrice = BigDecimal.ZERO,
                direction = PriceDirection.UNCHANGED,
                description = "Placeholder quote until WebSocket feed is connected",
                flashDirection = null
            )
        )
    )
    override val quotes: StateFlow<List<StockQuote>> = _quotes.asStateFlow()

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isFeedRunning = MutableStateFlow(false)
    override val isFeedRunning: StateFlow<Boolean> = _isFeedRunning.asStateFlow()

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        return quotes.map { stockQuotes ->
            stockQuotes.firstOrNull { quote ->
                quote.symbol.ticker.equals(symbol, ignoreCase = true)
            }
        }
    }

    override suspend fun startFeed() {
        socketClient.client()
        _isFeedRunning.value = true
        _connectionStatus.value = ConnectionStatus.CONNECTED
    }

    override suspend fun stopFeed() {
        _isFeedRunning.value = false
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }
}
