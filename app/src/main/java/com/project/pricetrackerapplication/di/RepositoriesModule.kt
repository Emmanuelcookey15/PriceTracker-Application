package com.project.pricetrackerapplication.di

import android.app.Application
import androidx.room.Room
import com.project.pricetrackerapplication.data.local.db.PriceTrackerDatabase
import com.project.pricetrackerapplication.data.repository.QuoteLocalDataSource
import com.project.pricetrackerapplication.data.repository.RealtimeFeedController
import com.project.pricetrackerapplication.data.repository.StockRepositoryImpl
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
        QuoteLocalDataSource(
            scope = get(ApplicationScopeQualifier),
            quoteDao = get()
        )
    }
    single {
        RealtimeFeedController(
            scope = get(ApplicationScopeQualifier),
            priceWebSocketClient = get(),
            quoteLocalDataSource = get(),
            json = get()
        )
    }
    single {
        StockRepositoryImpl(
            quoteLocalDataSource = get(),
            realtimeFeedController = get()
        )
    }
    single<StockRepository> { get<StockRepositoryImpl>() }
}
