package com.project.pricetrackerapplication.data.remote

import io.ktor.client.HttpClient

class StockTickerSocketClient(
    private val httpClientProvider: HttpClientProvider
) {
    suspend fun client(): HttpClient = httpClientProvider()
}
