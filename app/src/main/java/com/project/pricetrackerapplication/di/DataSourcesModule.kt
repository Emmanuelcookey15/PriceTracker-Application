package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.data.remote.KtorPriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import io.ktor.client.HttpClient
import org.koin.dsl.module

val dataSourcesModule = module {
    single<PriceWebSocketClient> {
        KtorPriceWebSocketClient(
            httpClient = get<HttpClient>(),
            json = get(),
            applicationScope = get(ApplicationScopeQualifier)
        )
    }
}
