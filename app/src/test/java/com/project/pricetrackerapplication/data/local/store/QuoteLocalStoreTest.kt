package com.project.pricetrackerapplication.data.local.store

import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.testutil.FakeQuoteDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuoteLocalStoreTest {

    @Test
    fun current_quotes_are_sorted_by_descending_price() = runTest {
        val quoteLocalStore = createQuoteLocalStore(backgroundScope)

        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "AAPL", price = 100.0, timestamp = 1L))
        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "MSFT", price = 320.0, timestamp = 2L))
        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "NVDA", price = 280.0, timestamp = 3L))
        advanceUntilIdle()

        val quotes = quoteLocalStore.currentQuotes()
        assertEquals(listOf("MSFT", "NVDA", "AAPL"), quotes.map { it.symbol.ticker })
    }

    @Test
    fun upsert_realtime_quote_tracks_price_direction_from_previous_value() = runTest {
        val quoteLocalStore = createQuoteLocalStore(backgroundScope)

        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "AAPL", price = 100.0, timestamp = 1L))
        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "AAPL", price = 120.0, timestamp = 2L))
        advanceUntilIdle()

        val increasedQuote = quoteLocalStore.getQuote("AAPL")!!
        assertEquals(PriceDirection.UP, increasedQuote.direction)
        assertEquals("100.0", increasedQuote.previousPrice.toPlainString())

        quoteLocalStore.upsertRealtimeQuote(RealtimeQuoteUpdate(symbol = "AAPL", price = 90.0, timestamp = 3L))
        advanceUntilIdle()

        val decreasedQuote = quoteLocalStore.getQuote("AAPL")!!
        assertEquals(PriceDirection.DOWN, decreasedQuote.direction)
        assertEquals("120.0", decreasedQuote.previousPrice.toPlainString())
    }

    private fun createQuoteLocalStore(scope: CoroutineScope): QuoteLocalStore {
        return QuoteLocalStore(
            scope = scope,
            quoteDao = FakeQuoteDao()
        )
    }
}
