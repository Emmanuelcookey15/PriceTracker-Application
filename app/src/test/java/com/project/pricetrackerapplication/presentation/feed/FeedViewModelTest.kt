package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.usecase.ObserveFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.StartFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.StopFeedUseCase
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
class FeedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun exposes_ui_state_from_observe_feed_use_case() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(stockQuote(symbol = "AMD")),
            initialConnectionStatus = ConnectionStatus.Connected,
            initialIsFeedRunning = true,
            initialHasReceivedData = true,
            initialHasAttemptedConnection = true
        )
        val viewModel = FeedViewModel(
            observeFeedUseCase = ObserveFeedUseCase(repository),
            startFeedUseCase = StartFeedUseCase(repository),
            stopFeedUseCase = StopFeedUseCase(repository),
            uiStateMapper = FeedUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()

        val uiState = viewModel.uiState.value as FeedUiState.Content
        assertEquals(ConnectionStatus.Connected, uiState.connectionStatus)
        assertEquals(true, uiState.isFeedRunning)
        assertEquals("AMD", uiState.quotes.single().symbol)

        collectionJob.cancel()
    }

    @Test
    fun toggle_feed_uses_start_and_stop_use_cases() = runTest {
        val repository = FakeStockRepository(initialIsFeedRunning = false)
        val viewModel = FeedViewModel(
            observeFeedUseCase = ObserveFeedUseCase(repository),
            startFeedUseCase = StartFeedUseCase(repository),
            stopFeedUseCase = StopFeedUseCase(repository),
            uiStateMapper = FeedUiStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.uiState.collectLatest { }
        }

        advanceUntilIdle()
        viewModel.toggleFeed()
        advanceUntilIdle()
        viewModel.toggleFeed()
        advanceUntilIdle()

        assertEquals(1, repository.startFeedCallCount)
        assertEquals(1, repository.stopFeedCallCount)
        assertEquals(false, viewModel.uiState.value.isFeedRunning)

        collectionJob.cancel()
    }
}
