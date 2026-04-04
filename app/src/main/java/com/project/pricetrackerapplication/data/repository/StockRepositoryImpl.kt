package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.core.lifecycle.AppShutdownable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class StockRepositoryImpl(
    private val quoteLocalDataSource: QuoteLocalDataSource,
    private val realtimeFeedController: RealtimeFeedController
) : StockRepository, AppShutdownable {

    override val quotes: StateFlow<List<StockQuote>> = quoteLocalDataSource.quotes
    override val connectionStatus: StateFlow<ConnectionStatus> = realtimeFeedController.connectionStatus
    override val isFeedRunning: StateFlow<Boolean> = realtimeFeedController.isFeedRunning
    override val lastError: StateFlow<StockFeedError?> = realtimeFeedController.lastError
    override val hasReceivedData: StateFlow<Boolean> = realtimeFeedController.hasReceivedData
    override val hasAttemptedConnection: StateFlow<Boolean> = realtimeFeedController.hasAttemptedConnection

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        return quoteLocalDataSource.observeSymbol(symbol)
    }

    override suspend fun startFeed() {
        realtimeFeedController.startFeed()
    }

    override suspend fun stopFeed() {
        realtimeFeedController.stopFeed()
    }

    override suspend fun shutdown() {
        realtimeFeedController.shutdown()
    }
}
