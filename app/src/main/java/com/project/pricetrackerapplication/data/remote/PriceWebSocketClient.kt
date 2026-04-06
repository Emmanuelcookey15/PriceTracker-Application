package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface PriceWebSocketClient {
    val connectionStatus: StateFlow<ConnectionStatus>
    val events: Flow<SocketEvent>

    // Runs the connection and reconnect loop until cancelled or disconnected.
    suspend fun runConnectionLoop()

    suspend fun send(message: String)

    suspend fun disconnect()
}
