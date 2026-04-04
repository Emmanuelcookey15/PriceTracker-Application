package com.project.pricetrackerapplication.core.lifecycle

interface AppShutdownable {
    suspend fun shutdown()
}
