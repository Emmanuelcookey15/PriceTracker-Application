package com.project.pricetrackerapplication.domain.repository

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface RealtimeSessionRepository {
    val connectionStatus: StateFlow<ConnectionStatus>
    val lastError: StateFlow<StockFeedError?>
    val hasReceivedData: StateFlow<Boolean>
    val fatalFailures: Flow<StockFeedError.Fatal>

    suspend fun runRealtimeConnectionLoop()

    suspend fun disconnectRealtimeSession()

    suspend fun collectRealtimeEvents()

    suspend fun publishRealtimeUpdates()

    fun resetRealtimeSession()

    fun clearRealtimeSessionError()
}
