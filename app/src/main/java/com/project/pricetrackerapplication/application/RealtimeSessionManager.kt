package com.project.pricetrackerapplication.application

import com.project.pricetrackerapplication.domain.usecase.StopFeedUseCase

class RealtimeSessionManager(
    private val stopFeedUseCase: StopFeedUseCase
) {
    suspend fun stopRealtimeSession() {
        stopFeedUseCase()
    }
}
