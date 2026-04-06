package com.project.pricetrackerapplication.di

import android.app.Application
import androidx.room.Room
import com.project.pricetrackerapplication.data.local.db.PriceTrackerDatabase
import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.data.realtime.RealtimeConnectionController
import com.project.pricetrackerapplication.data.realtime.RealtimeFeedPublisher
import com.project.pricetrackerapplication.data.realtime.RealtimeQuoteIngestor
import com.project.pricetrackerapplication.data.realtime.simulation.SimulatedPriceFeedPublisher
import com.project.pricetrackerapplication.data.repository.QuoteRepositoryImpl
import com.project.pricetrackerapplication.data.repository.RealtimeSessionRepositoryImpl
import com.project.pricetrackerapplication.domain.repository.RealtimeSessionRepository
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val repositoriesModule = module {
    single<CoroutineScope>(ApplicationScopeQualifier) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
    single {
        Room.databaseBuilder(
            get<Application>(),
            PriceTrackerDatabase::class.java,
            "price-tracker.db"
        ).build()
    }
    single { get<PriceTrackerDatabase>().quoteDao() }
    single {
        QuoteLocalStore(
            scope = get(ApplicationScopeQualifier),
            quoteDao = get()
        )
    }
    single {
        RealtimeConnectionController(priceWebSocketClient = get())
    }
    single {
        RealtimeQuoteIngestor(
            priceWebSocketClient = get(),
            quoteLocalStore = get()
        )
    }
    single {
        SimulatedPriceFeedPublisher(
            realtimeConnectionController = get(),
            priceWebSocketClient = get(),
            json = get(),
            realtimeFeedConfig = get()
        )
    }
    single<RealtimeFeedPublisher> { get<SimulatedPriceFeedPublisher>() }
    single {
        QuoteRepositoryImpl(
            quoteLocalStore = get(),
        )
    }
    single {
        RealtimeSessionRepositoryImpl(
            realtimeConnectionController = get(),
            realtimeQuoteIngestor = get(),
            realtimeFeedPublisher = get()
        )
    }
    single<StockRepository> { get<QuoteRepositoryImpl>() }
    single<RealtimeSessionRepository> { get<RealtimeSessionRepositoryImpl>() }
}
