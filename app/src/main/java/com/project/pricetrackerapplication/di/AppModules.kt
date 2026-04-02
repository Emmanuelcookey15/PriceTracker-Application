package com.project.pricetrackerapplication.di

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.data.local.PriceGenerator
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.data.remote.KtorPriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.repository.StockRepositoryImpl
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsViewModel
import com.project.pricetrackerapplication.presentation.feed.FeedViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val networkModule = module {
    single<Json> {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
    single<HttpClient> {
        HttpClient(OkHttp) {
            install(WebSockets)
            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }
}

val repositoryModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single<StockDescriptionProvider> { StockDescriptionProvider }
    single<PriceGenerator> { PriceGenerator }
    single<PriceWebSocketClient> {
        KtorPriceWebSocketClient(
            httpClient = get(),
            json = get()
        )
    }
    single<StockRepository> {
        StockRepositoryImpl(
            externalScope = get(),
            stockDescriptionProvider = get(),
            priceGenerator = get(),
            priceWebSocketClient = get()
        )
    }
}

val viewModelModule = module {
    viewModel {
        FeedViewModel(
            repository = get()
        )
    }
    viewModel { (savedStateHandle: SavedStateHandle) ->
        SymbolDetailsViewModel(
            savedStateHandle = savedStateHandle,
            repository = get()
        )
    }
}

val appModules = listOf(
    networkModule,
    repositoryModule,
    viewModelModule
)
