package com.project.pricetrackerapplication.domain.model

sealed interface ConnectionStatus {
    data object Idle : ConnectionStatus
    data object Connecting : ConnectionStatus
    data object Connected : ConnectionStatus
    data object Disconnected : ConnectionStatus
    data object Reconnecting : ConnectionStatus
}
