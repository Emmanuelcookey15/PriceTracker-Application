package com.project.pricetrackerapplication.di

import com.project.pricetrackerapplication.domain.usecase.ClearQuotesUseCase
import com.project.pricetrackerapplication.domain.usecase.ObserveQuotesUseCase
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolUseCase
import com.project.pricetrackerapplication.domain.usecase.RealtimeSessionUseCase
import org.koin.dsl.module

val useCasesModule = module {
    factory { ClearQuotesUseCase(stockRepository = get()) }
    factory { ObserveQuotesUseCase(stockRepository = get()) }
    factory { ObserveSymbolUseCase(stockRepository = get()) }
    factory { RealtimeSessionUseCase(realtimeSessionRepository = get()) }
}
