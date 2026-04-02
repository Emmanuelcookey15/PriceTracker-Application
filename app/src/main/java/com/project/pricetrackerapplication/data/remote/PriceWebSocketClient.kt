package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface PriceWebSocketClient {
    val connectionStatus: StateFlow<ConnectionStatus>
    val incomingMessages: Flow<SocketPriceMessage>

    suspend fun connect()

    suspend fun send(message: SocketPriceMessage)

    suspend fun disconnect()
}
