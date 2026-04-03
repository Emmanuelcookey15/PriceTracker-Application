package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.domain.usecase.ObserveFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolDetailsUseCase
import com.project.pricetrackerapplication.domain.usecase.StartFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.StopFeedUseCase
import org.koin.dsl.module

val useCasesModule = module {
    factory { StartFeedUseCase(stockRepository = get()) }
    factory { StopFeedUseCase(stockRepository = get()) }
    factory { ObserveFeedUseCase(stockRepository = get()) }
    factory { ObserveSymbolDetailsUseCase(stockRepository = get()) }
}
