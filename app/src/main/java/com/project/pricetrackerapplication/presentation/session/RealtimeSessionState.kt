package com.project.pricetrackerapplication.presentation.session

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError

data class RealtimeSessionState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.Idle,
    val isFeedRunning: Boolean = false,
    val lastError: StockFeedError? = null,
    val hasReceivedData: Boolean = false,
    val hasAttemptedConnection: Boolean = false
)
