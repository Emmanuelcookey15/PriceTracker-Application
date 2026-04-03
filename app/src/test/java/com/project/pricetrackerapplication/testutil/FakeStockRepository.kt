package com.project.pricetrackerapplication.testutil

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class FakeStockRepository(
    initialQuotes: List<StockQuote> = emptyList(),
    initialConnectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    initialIsFeedRunning: Boolean = false
) : StockRepository {

    private val descriptions = mutableMapOf<String, String>()

    override val quotes: MutableStateFlow<List<StockQuote>> = MutableStateFlow(initialQuotes)
    override val connectionStatus: MutableStateFlow<ConnectionStatus> =
        MutableStateFlow(initialConnectionStatus)
    override val isFeedRunning: MutableStateFlow<Boolean> = MutableStateFlow(initialIsFeedRunning)

    var startFeedCallCount: Int = 0
        private set
    var stopFeedCallCount: Int = 0
        private set

    override fun getSymbolDescription(symbol: String): String {
        val normalizedSymbol = symbol.uppercase()
        return descriptions[normalizedSymbol] ?: "No description for $normalizedSymbol"
    }

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        val normalizedSymbol = symbol.uppercase()
        return quotes.map { currentQuotes ->
            currentQuotes.firstOrNull { it.symbol.ticker.uppercase() == normalizedSymbol }
        }
    }

    override suspend fun startFeed() {
        startFeedCallCount += 1
        isFeedRunning.value = true
    }

    override suspend fun stopFeed() {
        stopFeedCallCount += 1
        isFeedRunning.value = false
    }

    fun setDescription(symbol: String, description: String) {
        descriptions[symbol.uppercase()] = description
    }
}
