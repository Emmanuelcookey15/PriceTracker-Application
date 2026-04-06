package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.repository.RealtimeSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class RealtimeSessionUseCase(
    private val realtimeSessionRepository: RealtimeSessionRepository
) {
    val state: Flow<RealtimeSessionData> = combine(
        realtimeSessionRepository.connectionStatus,
        realtimeSessionRepository.lastError,
        realtimeSessionRepository.hasReceivedData
    ) { connectionStatus, lastError, hasReceivedData ->
        RealtimeSessionData(
            connectionStatus = connectionStatus,
            lastError = lastError,
            hasReceivedData = hasReceivedData
        )
    }

    val fatalFailures: Flow<StockFeedError.Fatal> = realtimeSessionRepository.fatalFailures

    suspend fun runConnectionLoop() {
        realtimeSessionRepository.runRealtimeConnectionLoop()
    }

    suspend fun disconnect() {
        realtimeSessionRepository.disconnectRealtimeSession()
    }

    suspend fun collectEvents() {
        realtimeSessionRepository.collectRealtimeEvents()
    }

    suspend fun publishUpdates() {
        realtimeSessionRepository.publishRealtimeUpdates()
    }

    fun reset() {
        realtimeSessionRepository.resetRealtimeSession()
    }

    fun clearError() {
        realtimeSessionRepository.clearRealtimeSessionError()
    }
}

data class RealtimeSessionData(
    val connectionStatus: com.project.pricetrackerapplication.domain.model.ConnectionStatus,
    val lastError: StockFeedError?,
    val hasReceivedData: Boolean
)
