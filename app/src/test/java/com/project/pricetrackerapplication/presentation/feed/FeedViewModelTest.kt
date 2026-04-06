package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.usecase.ObserveQuotesUseCase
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
    fun exposes_content_state_from_observe_quotes_use_case() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(stockQuote(symbol = "AMD"))
        )
        val viewModel = FeedViewModel(
            observeQuotesUseCase = ObserveQuotesUseCase(repository),
            contentStateMapper = FeedContentStateMapper()
        )
        val collectionJob = backgroundScope.launch {
            viewModel.contentState.collectLatest { }
        }

        advanceUntilIdle()

        val contentState = viewModel.contentState.value
        assertEquals("AMD", contentState.quotes.single().symbol)

        collectionJob.cancel()
    }
}
