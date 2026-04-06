package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class QuoteRepositoryImpl(
    private val quoteLocalStore: QuoteLocalStore
) : StockRepository {

    override val quotes: StateFlow<List<StockQuote>> = quoteLocalStore.quotes

    override fun observeSymbol(symbol: String): Flow<StockQuote?> {
        return quoteLocalStore.observeSymbol(symbol)
    }

    override suspend fun clearQuotes() {
        quoteLocalStore.clear()
    }
}
