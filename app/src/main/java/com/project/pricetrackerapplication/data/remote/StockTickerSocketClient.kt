package com.project.pricetrackerapplication.data.remote

import io.ktor.client.HttpClient

class StockTickerSocketClient(
    private val client: HttpClient
) {
    fun client(): HttpClient = client
}
