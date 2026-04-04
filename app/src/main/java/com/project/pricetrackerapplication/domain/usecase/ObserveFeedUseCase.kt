package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveFeedUseCase(
    private val stockRepository: StockRepository
) {
    operator fun invoke(): Flow<FeedData> = combine(
        stockRepository.connectionStatus,
        stockRepository.isFeedRunning,
        stockRepository.lastError,
        stockRepository.hasReceivedData,
        stockRepository.hasAttemptedConnection
    ) { connectionStatus, isFeedRunning, lastError, hasReceivedData, hasAttemptedConnection ->
        FeedMeta(
            connectionStatus = connectionStatus,
            isFeedRunning = isFeedRunning,
            lastError = lastError,
            hasReceivedData = hasReceivedData,
            hasAttemptedConnection = hasAttemptedConnection
        )
    }.combine(stockRepository.quotes) { feedMeta, quotes ->
        FeedData(
            connectionStatus = feedMeta.connectionStatus,
            isFeedRunning = feedMeta.isFeedRunning,
            lastError = feedMeta.lastError,
            hasReceivedData = feedMeta.hasReceivedData,
            hasAttemptedConnection = feedMeta.hasAttemptedConnection,
            quotes = quotes
        )
    }
}

private data class FeedMeta(
    val connectionStatus: ConnectionStatus,
    val isFeedRunning: Boolean,
    val lastError: StockFeedError?,
    val hasReceivedData: Boolean,
    val hasAttemptedConnection: Boolean
)

data class FeedData(
    val connectionStatus: ConnectionStatus,
    val isFeedRunning: Boolean,
    val lastError: StockFeedError?,
    val hasReceivedData: Boolean,
    val hasAttemptedConnection: Boolean,
    val quotes: List<StockQuote>
)
