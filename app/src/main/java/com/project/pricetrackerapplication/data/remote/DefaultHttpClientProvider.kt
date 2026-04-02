package com.project.pricetrackerapplication.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets

class DefaultHttpClientProvider : HttpClientProvider {
    override suspend fun invoke(): HttpClient = HttpClient(OkHttp) {
        install(WebSockets)
        install(Logging) {
            level = LogLevel.BODY
        }
    }
}
