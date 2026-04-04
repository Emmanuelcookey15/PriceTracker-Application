package com.project.pricetrackerapplication.testutil

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeStockRepository(
    initialQuotes: List<StockQuote> = emptyList(),
    initialConnectionStatus: ConnectionStatus = ConnectionStatus.Idle,
    initialIsFeedRunning: Boolean = false,
    initialLastError: StockFeedError? = null,
    initialHasReceivedData: Boolean = initialQuotes.isNotEmpty(),
    initialHasAttemptedConnection: Boolean = false
) : StockRepository {

    override val quotes: MutableStateFlow<List<StockQuote>> = MutableStateFlow(initialQuotes)
    override val connectionStatus: MutableStateFlow<ConnectionStatus> =
        MutableStateFlow(initialConnectionStatus)
    override val isFeedRunning: MutableStateFlow<Boolean> = MutableStateFlow(initialIsFeedRunning)
    override val lastError: MutableStateFlow<StockFeedError?> = MutableStateFlow(initialLastError)
    override val hasReceivedData: MutableStateFlow<Boolean> = MutableStateFlow(initialHasReceivedData)
    override val hasAttemptedConnection: MutableStateFlow<Boolean> =
        MutableStateFlow(initialHasAttemptedConnection)

    var startFeedCallCount: Int = 0
        private set
    var stopFeedCallCount: Int = 0
        private set

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        val normalizedSymbol = symbol.uppercase()
        return quotes.map { currentQuotes ->
            currentQuotes.firstOrNull { it.symbol.ticker.uppercase() == normalizedSymbol }
        }
    }

    override suspend fun startFeed() {
        startFeedCallCount += 1
        isFeedRunning.value = true
        hasAttemptedConnection.value = true
    }

    override suspend fun stopFeed() {
        stopFeedCallCount += 1
        isFeedRunning.value = false
    }
}
