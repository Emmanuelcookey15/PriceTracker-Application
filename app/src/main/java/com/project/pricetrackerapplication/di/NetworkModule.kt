package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.BuildConfig
import com.project.pricetrackerapplication.core.network.DefaultHttpClientProvider
import com.project.pricetrackerapplication.core.network.HttpClientProvider
import com.project.pricetrackerapplication.core.network.NetworkConfig
import com.project.pricetrackerapplication.data.realtime.config.RealtimeFeedConfig
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single<Json> {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
    single {
        if (BuildConfig.DEBUG) {
            NetworkConfig.debug()
        } else {
            NetworkConfig.release()
        }
    }
    single {
        if (BuildConfig.DEBUG) {
            RealtimeFeedConfig.debug()
        } else {
            RealtimeFeedConfig.release()
        }
    }
    single {
        val networkConfig: NetworkConfig = get()
        DefaultHttpClientProvider(
            isLoggingEnabled = networkConfig.isLoggingEnabled,
            loggingLevel = networkConfig.loggingLevel,
            connectTimeoutMillis = networkConfig.connectTimeoutMillis,
            requestTimeoutMillis = networkConfig.requestTimeoutMillis,
            socketTimeoutMillis = networkConfig.socketTimeoutMillis
        )
    }
    single<HttpClientProvider> { get<DefaultHttpClientProvider>() }
    single<HttpClient> { get<HttpClientProvider>().get() }
}
