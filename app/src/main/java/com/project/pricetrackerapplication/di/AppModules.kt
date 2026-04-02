package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.data.remote.StockTickerSocketClient
import com.project.pricetrackerapplication.data.repository.StockRepositoryImpl
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.presentation.tracker.TrackerViewModel
import androidx.lifecycle.SavedStateHandle
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<StockRepository> { StockRepositoryImpl(socketClient = get()) }
}

val networkModule = module {
    single {
        HttpClient(OkHttp) {
            install(WebSockets)
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
            }
        }
    }

    single {
        StockTickerSocketClient(
            client = get()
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
