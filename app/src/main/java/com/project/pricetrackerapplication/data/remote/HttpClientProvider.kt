package com.project.pricetrackerapplication.data.remote

import io.ktor.client.HttpClient

interface HttpClientProvider {
    suspend operator fun invoke(): HttpClient
}
