package com.project.pricetrackerapplication.data.realtime

import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import kotlinx.coroutines.flow.StateFlow

class RealtimeConnectionController(
    private val priceWebSocketClient: PriceWebSocketClient
) {
    val connectionStatus: StateFlow<ConnectionStatus> = priceWebSocketClient.connectionStatus

    suspend fun runConnectionLoop() {
        priceWebSocketClient.runConnectionLoop()
    }

    suspend fun disconnect() {
        priceWebSocketClient.disconnect()
    }
}
