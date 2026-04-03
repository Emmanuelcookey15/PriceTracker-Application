package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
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
        stockRepository.quotes
    ) { connectionStatus, isFeedRunning, quotes ->
        FeedData(
            connectionStatus = connectionStatus,
            isFeedRunning = isFeedRunning,
            quotes = quotes
        )
    }
}

data class FeedData(
    val connectionStatus: ConnectionStatus,
    val isFeedRunning: Boolean,
    val quotes: List<StockQuote>
)
