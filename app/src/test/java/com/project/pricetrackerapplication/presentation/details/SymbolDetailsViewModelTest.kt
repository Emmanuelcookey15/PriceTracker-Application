package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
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
            initialQuotes = listOf(stockQuote(symbol = "NFLX", description = "Netflix, Inc.")),
            initialConnectionStatus = ConnectionStatus.Connected,
            initialIsFeedRunning = true,
            initialHasReceivedData = true,
            initialHasAttemptedConnection = true
        )
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "NFLX")),
            observeSymbolDetailsUseCase = ObserveSymbolDetailsUseCase(repository),
            uiStateMapper = SymbolDetailsUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        val uiState = viewModel.uiState.value as SymbolDetailsUiState.Content
        assertEquals("NFLX", uiState.symbol)
        assertEquals("$123.45", uiState.currentPrice)
        assertEquals("Netflix, Inc.", uiState.description)

        collectionJob.cancel()
    }

    @Test
    fun exposes_fallback_description_when_quote_is_missing() = runTest {
        val repository = FakeStockRepository()
        repository.hasReceivedData.value = true
        repository.hasAttemptedConnection.value = true
        repository.connectionStatus.value = ConnectionStatus.Connected
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "SHOP")),
            observeSymbolDetailsUseCase = ObserveSymbolDetailsUseCase(repository),
            uiStateMapper = SymbolDetailsUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        val uiState = viewModel.uiState.value as SymbolDetailsUiState.Empty
        assertEquals("SHOP", uiState.symbol)

        collectionJob.cancel()
    }

    @Test
    fun updates_current_price_and_direction_when_selected_symbol_quote_changes() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(
                stockQuote(
                    symbol = "NFLX",
                    currentPrice = "123.45",
                    previousPrice = "120.00",
                    direction = com.project.pricetrackerapplication.domain.model.PriceDirection.UP,
                    description = "Netflix, Inc."
                )
            ),
            initialConnectionStatus = ConnectionStatus.Connected,
            initialIsFeedRunning = true,
            initialHasReceivedData = true,
            initialHasAttemptedConnection = true
        )
        val viewModel = SymbolDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(NavRoutes.SYMBOL_ARGUMENT to "NFLX")),
            observeSymbolDetailsUseCase = ObserveSymbolDetailsUseCase(repository),
            uiStateMapper = SymbolDetailsUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        repository.quotes.value = listOf(
            stockQuote(
                symbol = "NFLX",
                currentPrice = "118.10",
                previousPrice = "123.45",
                direction = com.project.pricetrackerapplication.domain.model.PriceDirection.DOWN,
                description = "Netflix, Inc."
            )
        )
        advanceUntilIdle()

        val uiState = viewModel.uiState.value as SymbolDetailsUiState.Content
        assertEquals("$118.10", uiState.currentPrice)
        assertEquals(com.project.pricetrackerapplication.domain.model.PriceDirection.DOWN, uiState.priceDirection)

        collectionJob.cancel()
    }
}
