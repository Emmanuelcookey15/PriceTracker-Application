package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.testutil.FakeStockRepository
import com.project.pricetrackerapplication.testutil.stockQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveSymbolDetailsUseCaseTest {

    @Test
    fun emits_quote_and_repository_fallback_description() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(stockQuote(symbol = "AAPL", description = "Apple Inc."))
        )
        repository.setDescription("AAPL", "Fallback Apple")

        val result = ObserveSymbolDetailsUseCase(repository).invoke("AAPL").first()

        assertEquals("AAPL", result.symbol)
        assertEquals("Apple Inc.", result.quote?.description)
        assertEquals("Fallback Apple", result.fallbackDescription)
    }

    @Test
    fun initial_returns_fallback_when_quote_is_missing() {
        val repository = FakeStockRepository()
        repository.setDescription("TSLA", "Tesla, Inc.")

        val result = ObserveSymbolDetailsUseCase(repository).initial("TSLA")

        assertEquals("TSLA", result.symbol)
        assertNull(result.quote)
        assertEquals("Tesla, Inc.", result.fallbackDescription)
    }
}
