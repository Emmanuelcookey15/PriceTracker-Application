package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.application.RealtimeSessionManager
import com.project.pricetrackerapplication.core.network.DefaultHttpClientProvider
import com.project.pricetrackerapplication.data.repository.StockRepositoryImpl
import com.project.pricetrackerapplication.core.lifecycle.AppShutdownManager
import com.project.pricetrackerapplication.core.lifecycle.AppShutdownable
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
            appScope = get(ApplicationScopeQualifier),
            realtimeSessionManager = get()
        )
    }
    single {
        AppShutdownManager(
            appScope = get(ApplicationScopeQualifier),
            shutdownables = listOf<AppShutdownable>(
                get<StockRepositoryImpl>(),
                get<DefaultHttpClientProvider>()
            )
        )
    }
}
