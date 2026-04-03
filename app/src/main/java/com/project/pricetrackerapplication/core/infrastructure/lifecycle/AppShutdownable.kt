package com.project.pricetrackerapplication.core.infrastructure.lifecycle

interface AppShutdownable {
    suspend fun shutdown()
}
