package com.project.pricetrackerapplication.di

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsUiStateMapper
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsViewModel
import com.project.pricetrackerapplication.presentation.feed.FeedUiStateMapper
import com.project.pricetrackerapplication.presentation.feed.FeedViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    single { FeedUiStateMapper() }
    single { SymbolDetailsUiStateMapper() }
    viewModel {
        FeedViewModel(
            observeFeedUseCase = get(),
            startFeedUseCase = get(),
            stopFeedUseCase = get(),
            uiStateMapper = get()
        )
    }
    viewModel { (savedStateHandle: SavedStateHandle) ->
        SymbolDetailsViewModel(
            savedStateHandle = savedStateHandle,
            observeSymbolDetailsUseCase = get(),
            uiStateMapper = get()
        )
    }
}
