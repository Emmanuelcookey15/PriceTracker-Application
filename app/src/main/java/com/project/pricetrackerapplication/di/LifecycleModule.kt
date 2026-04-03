package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.application.RealtimeSessionManager
import com.project.pricetrackerapplication.core.infrastructure.network.DefaultHttpClientProvider
import com.project.pricetrackerapplication.data.repository.RealtimeQuoteRepository
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownManager
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownable
import com.project.pricetrackerapplication.lifecycle.AppLifecycleManager
import org.koin.dsl.module

val lifecycleModule = module {
    single {
        RealtimeSessionManager(
            stopFeedUseCase = get()
        )
    }
    single {
        AppLifecycleManager(
            appScope = get(),
            realtimeSessionManager = get()
        )
    }
    single {
        AppShutdownManager(
            appScope = get(),
            shutdownables = listOf<AppShutdownable>(
                get<RealtimeQuoteRepository>(),
                get<DefaultHttpClientProvider>()
            )
        )
    }
}
