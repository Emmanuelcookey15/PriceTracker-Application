package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.realtime.RealtimeConnectionController
import com.project.pricetrackerapplication.data.realtime.RealtimeFeedPublisher
import com.project.pricetrackerapplication.data.realtime.RealtimeQuoteIngestor
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.repository.RealtimeSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class RealtimeSessionRepositoryImpl(
    private val realtimeConnectionController: RealtimeConnectionController,
    private val realtimeQuoteIngestor: RealtimeQuoteIngestor,
    private val realtimeFeedPublisher: RealtimeFeedPublisher
) : RealtimeSessionRepository {

    override val connectionStatus: StateFlow<ConnectionStatus> =
        realtimeConnectionController.connectionStatus
    override val lastError: StateFlow<StockFeedError?> = realtimeQuoteIngestor.lastError
    override val hasReceivedData: StateFlow<Boolean> = realtimeQuoteIngestor.hasReceivedData
    override val fatalFailures: Flow<StockFeedError.Fatal> = realtimeQuoteIngestor.fatalFailures

    override suspend fun runRealtimeConnectionLoop() {
        realtimeConnectionController.runConnectionLoop()
    }

    override suspend fun disconnectRealtimeSession() {
        realtimeConnectionController.disconnect()
    }

    override suspend fun collectRealtimeEvents() {
        realtimeQuoteIngestor.collectEvents()
    }

    override suspend fun publishRealtimeUpdates() {
        realtimeFeedPublisher.publish()
    }

    override fun resetRealtimeSession() {
        realtimeQuoteIngestor.reset()
        realtimeFeedPublisher.reset()
    }

    override fun clearRealtimeSessionError() {
        realtimeQuoteIngestor.clearLastError()
    }
}
