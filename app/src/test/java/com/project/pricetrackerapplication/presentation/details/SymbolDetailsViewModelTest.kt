package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolDetailsUseCase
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
        repository.setDescription("NFLX", "Netflix fallback")
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "NFLX")),
            observeSymbolDetailsUseCase = ObserveSymbolDetailsUseCase(repository),
            uiStateMapper = SymbolDetailsUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        assertEquals("NFLX", viewModel.uiState.value.symbol)
        assertEquals("$123.45", viewModel.uiState.value.currentPrice)
        assertEquals("Netflix, Inc.", viewModel.uiState.value.description)

        collectionJob.cancel()
    }

    @Test
    fun exposes_fallback_description_when_quote_is_missing() = runTest {
        val repository = FakeStockRepository()
        repository.setDescription("SHOP", "Shopify Inc.")
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "SHOP")),
            observeSymbolDetailsUseCase = ObserveSymbolDetailsUseCase(repository),
            uiStateMapper = SymbolDetailsUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        assertEquals("SHOP", viewModel.uiState.value.symbol)
        assertEquals("--", viewModel.uiState.value.currentPrice)
        assertEquals("Shopify Inc.", viewModel.uiState.value.description)

        collectionJob.cancel()
    }
}
