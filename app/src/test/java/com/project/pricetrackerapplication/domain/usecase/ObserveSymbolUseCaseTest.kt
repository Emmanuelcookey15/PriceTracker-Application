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
class ObserveSymbolUseCaseTest {

    @Test
    fun emits_quote_for_requested_symbol() = runTest {
        val repository = FakeStockRepository(
            initialQuotes = listOf(stockQuote(symbol = "AAPL", description = "Apple Inc."))
        )

        val result = ObserveSymbolUseCase(repository).invoke("AAPL").first()

        assertEquals("Apple Inc.", result?.description)
    }

    @Test
    fun emits_null_when_quote_is_missing() = runTest {
        val repository = FakeStockRepository()

        val result = ObserveSymbolUseCase(repository).invoke("TSLA").first()

        assertNull(result)
    }
}
