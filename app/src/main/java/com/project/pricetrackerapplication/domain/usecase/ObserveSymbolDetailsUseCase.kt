package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ObserveSymbolDetailsUseCase(
    private val stockRepository: StockRepository
) {
    operator fun invoke(symbol: String): Flow<SymbolDetailsData> {
        return combine(
            stockRepository.connectionStatus,
            stockRepository.isFeedRunning,
            stockRepository.lastError,
            stockRepository.hasReceivedData,
            stockRepository.hasAttemptedConnection
        ) { connectionStatus, isFeedRunning, lastError, hasReceivedData, hasAttemptedConnection ->
            SymbolDetailsMeta(
                connectionStatus = connectionStatus,
                isFeedRunning = isFeedRunning,
                lastError = lastError,
                hasReceivedData = hasReceivedData,
                hasAttemptedConnection = hasAttemptedConnection
            )
        }.combine(stockRepository.observeSymbol(symbol)) { meta, quote ->
            SymbolDetailsData(
                symbol = symbol,
                quote = quote,
                connectionStatus = meta.connectionStatus,
                isFeedRunning = meta.isFeedRunning,
                lastError = meta.lastError,
                hasReceivedData = meta.hasReceivedData,
                hasAttemptedConnection = meta.hasAttemptedConnection
            )
        }
    }

    fun initial(symbol: String): SymbolDetailsData = SymbolDetailsData(
        symbol = symbol,
        quote = null,
        connectionStatus = ConnectionStatus.Idle,
        isFeedRunning = false,
        lastError = null,
        hasReceivedData = false,
        hasAttemptedConnection = false
    )
}

data class SymbolDetailsData(
    val symbol: String,
    val quote: StockQuote?,
    val connectionStatus: ConnectionStatus,
    val isFeedRunning: Boolean,
    val lastError: StockFeedError?,
    val hasReceivedData: Boolean,
    val hasAttemptedConnection: Boolean
)

private data class SymbolDetailsMeta(
    val connectionStatus: ConnectionStatus,
    val isFeedRunning: Boolean,
    val lastError: StockFeedError?,
    val hasReceivedData: Boolean,
    val hasAttemptedConnection: Boolean
)
