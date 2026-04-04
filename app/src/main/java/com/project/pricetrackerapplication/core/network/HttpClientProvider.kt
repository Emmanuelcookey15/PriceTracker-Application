package com.project.pricetrackerapplication.core.network

import io.ktor.client.HttpClient

interface HttpClientProvider {
    fun get(): HttpClient
}
