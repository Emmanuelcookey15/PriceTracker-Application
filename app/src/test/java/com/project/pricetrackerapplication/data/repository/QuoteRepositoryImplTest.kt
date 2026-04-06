package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.testutil.FakeQuoteDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuoteRepositoryImplTest {

    @Test
    fun clear_quotes_removes_cached_quotes_and_observed_symbol() = runTest {
        val quoteLocalStore = createQuoteLocalStore(backgroundScope)
        quoteLocalStore.upsertRealtimeQuote(
            RealtimeQuoteUpdate(symbol = "AAPL", price = 100.0, timestamp = 1L)
        )
        advanceUntilIdle()

        val repository = QuoteRepositoryImpl(quoteLocalStore = quoteLocalStore)

        repository.clearQuotes()
        advanceUntilIdle()

        assertEquals(emptyList<com.project.pricetrackerapplication.domain.model.StockQuote>(), repository.quotes.value)
        assertNull(repository.observeSymbol("AAPL").first())
    }

    private fun createQuoteLocalStore(scope: CoroutineScope): QuoteLocalStore {
        return QuoteLocalStore(
            scope = scope,
            quoteDao = FakeQuoteDao()
        )
    }
}
