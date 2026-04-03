package com.project.pricetrackerapplication.di

import android.app.Application
import androidx.room.Room
import com.project.pricetrackerapplication.data.local.db.PriceTrackerDatabase
import com.project.pricetrackerapplication.data.repository.FeedSessionController
import com.project.pricetrackerapplication.data.repository.QuoteStore
import com.project.pricetrackerapplication.data.repository.RealtimeQuoteRepository
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val repositoriesModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single {
        Room.databaseBuilder(
            get<Application>(),
            PriceTrackerDatabase::class.java,
            "price-tracker.db"
        ).build()
    }
    single { get<PriceTrackerDatabase>().quoteDao() }
    single {
        QuoteStore(
            scope = get(),
            quoteDao = get(),
            symbolMetadataDataSource = get(),
            quoteSimulator = get(),
            quoteSeeder = get()
        )
    }
    single {
        FeedSessionController(
            scope = get(),
            priceWebSocketClient = get(),
            quoteSimulator = get(),
            quoteStore = get()
        )
    }
    single {
        RealtimeQuoteRepository(
            quoteStore = get(),
            feedSessionController = get()
        )
    }
    single<StockRepository> { get<RealtimeQuoteRepository>() }
}
