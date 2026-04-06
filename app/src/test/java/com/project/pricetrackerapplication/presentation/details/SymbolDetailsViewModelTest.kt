package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolUseCase
import com.project.pricetrackerapplication.navigation.NavRoutes
import com.project.pricetrackerapplication.testutil.FakeStockRepository
import com.project.pricetrackerapplication.testutil.MainDispatcherRule
import com.project.pricetrackerapplication.testutil.stockQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SymbolDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun maps_selected_symbol_from_saved_state_handle() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(stockQuote(symbol = "NFLX", description = "Netflix, Inc."))
        )
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "NFLX")),
            observeSymbolUseCase = ObserveSymbolUseCase(repository),
            contentStateMapper = SymbolDetailsContentStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.contentState.collectLatest { }
        }

        advanceUntilIdle()

        val contentState = viewModel.contentState.value
        assertEquals("NFLX", contentState.symbol)
        assertEquals("$123.45", contentState.quote?.currentPrice)
        assertEquals("Netflix, Inc.", contentState.quote?.description)

        collectionJob.cancel()
    }

    @Test
    fun exposes_null_quote_when_selected_symbol_is_missing() = runTest {
        val repository = FakeStockRepository()
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "SHOP")),
            observeSymbolUseCase = ObserveSymbolUseCase(repository),
            contentStateMapper = SymbolDetailsContentStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.contentState.collectLatest { }
        }

        advanceUntilIdle()

        val contentState = viewModel.contentState.value
        assertEquals("SHOP", contentState.symbol)
        assertEquals(null, contentState.quote)

        collectionJob.cancel()
    }
}
