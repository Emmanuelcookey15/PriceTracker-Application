package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.data.repository.QuoteUpdate
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface PriceWebSocketClient : AppShutdownable {
    val connectionStatus: StateFlow<ConnectionStatus>
    val incomingMessages: Flow<QuoteUpdate>

    suspend fun connect()

    suspend fun send(message: QuoteUpdate)

    suspend fun disconnect()
}
