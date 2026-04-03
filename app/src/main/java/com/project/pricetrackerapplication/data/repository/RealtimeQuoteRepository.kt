package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class RealtimeQuoteRepository(
    private val quoteStore: QuoteStore,
    private val feedSessionController: FeedSessionController
) : StockRepository, AppShutdownable {

    override val quotes: StateFlow<List<StockQuote>> = quoteStore.quotes
    override val connectionStatus: StateFlow<ConnectionStatus> = feedSessionController.connectionStatus
    override val isFeedRunning: StateFlow<Boolean> = feedSessionController.isFeedRunning

    override fun getSymbolDescription(symbol: String): String {
        return quoteStore.getSymbolDescription(symbol)
    }

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        return quoteStore.observeSymbol(symbol)
    }

    override suspend fun startFeed() {
        feedSessionController.startFeed()
    }

    override suspend fun stopFeed() {
        feedSessionController.stopFeed()
    }

    override suspend fun shutdown() {
        feedSessionController.shutdown()
    }
}
