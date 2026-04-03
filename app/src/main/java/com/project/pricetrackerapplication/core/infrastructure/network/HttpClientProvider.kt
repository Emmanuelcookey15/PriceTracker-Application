package com.project.pricetrackerapplication.core.infrastructure.network

import io.ktor.client.HttpClient

interface HttpClientProvider {
    fun get(): HttpClient
}
