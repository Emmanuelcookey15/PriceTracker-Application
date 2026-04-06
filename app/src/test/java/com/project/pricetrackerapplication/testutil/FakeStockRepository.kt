package com.project.pricetrackerapplication.testutil

import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeStockRepository(
    initialQuotes: List<StockQuote> = emptyList()
) : StockRepository {

    override val quotes: MutableStateFlow<List<StockQuote>> = MutableStateFlow(initialQuotes)

    var clearQuotesCallCount: Int = 0
        private set

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        val normalizedSymbol = symbol.uppercase()
        return quotes.map { currentQuotes ->
            currentQuotes.firstOrNull { it.symbol.ticker.uppercase() == normalizedSymbol }
        }
    }

    override suspend fun clearQuotes() {
        clearQuotesCallCount += 1
        quotes.value = emptyList()
    }
}
