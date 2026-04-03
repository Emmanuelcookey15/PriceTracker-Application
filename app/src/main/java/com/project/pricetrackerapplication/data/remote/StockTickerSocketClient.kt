package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.core.infrastructure.network.HttpClientProvider
import io.ktor.client.HttpClient

class StockTickerSocketClient(
    private val httpClientProvider: HttpClientProvider
) {
    fun client(): HttpClient = httpClientProvider.get()
}
