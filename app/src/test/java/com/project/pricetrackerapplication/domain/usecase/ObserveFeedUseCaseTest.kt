package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.testutil.FakeStockRepository
import com.project.pricetrackerapplication.testutil.stockQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveFeedUseCaseTest {

    @Test
    fun emits_combined_feed_data_from_repository_state() = runTest {
        val quotes = listOf(
            stockQuote(symbol = "AAPL"),
            stockQuote(symbol = "MSFT", currentPrice = "250.00", previousPrice = "255.00")
        )
        val repository = FakeStockRepository(
            initialQuotes = quotes,
            initialConnectionStatus = ConnectionStatus.Connected,
            initialIsFeedRunning = true,
            initialHasReceivedData = true,
            initialHasAttemptedConnection = true
        )

        val result = ObserveFeedUseCase(repository).invoke().first()

        assertEquals(ConnectionStatus.Connected, result.connectionStatus)
        assertEquals(true, result.isFeedRunning)
        assertEquals(true, result.hasReceivedData)
        assertEquals(quotes, result.quotes)
    }
}
