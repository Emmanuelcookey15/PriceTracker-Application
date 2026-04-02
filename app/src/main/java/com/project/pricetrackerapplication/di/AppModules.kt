package com.project.pricetrackerapplication.di

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.data.remote.DefaultHttpClientProvider
import com.project.pricetrackerapplication.data.remote.HttpClientProvider
import com.project.pricetrackerapplication.data.remote.KtorPriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.StockTickerSocketClient
import com.project.pricetrackerapplication.data.repository.StockRepositoryImpl
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.presentation.tracker.TrackerViewModel
import kotlinx.serialization.json.Json
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<StockRepository> { StockRepositoryImpl(socketClient = get()) }
}

val networkModule = module {
    single<HttpClientProvider> { DefaultHttpClientProvider() }
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
    single<PriceWebSocketClient> {
        KtorPriceWebSocketClient(
            httpClientProvider = get(),
            json = get()
        )
    }

    single {
        StockTickerSocketClient(
            httpClientProvider = get()
        )
    }
}

val presentationModule = module {
    viewModel { (savedStateHandle: SavedStateHandle) ->
        TrackerViewModel(
            repository = get(),
            savedStateHandle = savedStateHandle
        )
    }
}
