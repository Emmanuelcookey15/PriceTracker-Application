package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.data.local.QuoteSeeder
import com.project.pricetrackerapplication.data.local.QuoteSimulator
import com.project.pricetrackerapplication.data.local.SimulatedPriceGenerator
import com.project.pricetrackerapplication.data.local.StockSeedDataProvider
import com.project.pricetrackerapplication.data.local.StaticSymbolMetadataDataSource
import com.project.pricetrackerapplication.data.local.SymbolMetadataDataSource
import com.project.pricetrackerapplication.data.remote.KtorPriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import io.ktor.client.HttpClient
import org.koin.dsl.module

val dataSourcesModule = module {
    single<SymbolMetadataDataSource> { StaticSymbolMetadataDataSource() }
    single<QuoteSimulator> { SimulatedPriceGenerator() }
    single<QuoteSeeder> {
        StockSeedDataProvider(
            symbolMetadataDataSource = get()
        )
    }
    single<PriceWebSocketClient> {
        KtorPriceWebSocketClient(
            httpClient = get<HttpClient>(),
            json = get()
        )
    }
}
