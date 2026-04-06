package com.project.pricetrackerapplication.di

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsContentStateMapper
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsViewModel
import com.project.pricetrackerapplication.presentation.feed.FeedContentStateMapper
import com.project.pricetrackerapplication.presentation.feed.FeedViewModel
import com.project.pricetrackerapplication.presentation.session.RealtimeSessionViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    single { FeedContentStateMapper() }
    single { SymbolDetailsContentStateMapper() }
    viewModel {
        RealtimeSessionViewModel(
            clearQuotesUseCase = get(),
            realtimeSessionUseCase = get()
        )
    }
    viewModel {
        FeedViewModel(
            observeQuotesUseCase = get(),
            contentStateMapper = get()
        )
    }
    viewModel { (savedStateHandle: SavedStateHandle) ->
        SymbolDetailsViewModel(
            savedStateHandle = savedStateHandle,
            observeSymbolUseCase = get(),
            contentStateMapper = get()
        )
    }
}
