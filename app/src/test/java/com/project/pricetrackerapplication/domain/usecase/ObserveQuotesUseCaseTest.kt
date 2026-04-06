package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.testutil.FakeStockRepository
import com.project.pricetrackerapplication.testutil.stockQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveQuotesUseCaseTest {

    @Test
    fun returns_repository_quotes_state() {
        val quotes = listOf(
            stockQuote(symbol = "AAPL"),
            stockQuote(symbol = "MSFT", currentPrice = "250.00", previousPrice = "255.00")
        )
        val repository = FakeStockRepository(initialQuotes = quotes)

        val result = ObserveQuotesUseCase(repository).invoke().value

        assertEquals(quotes, result)
    }
}
