package com.project.pricetrackerapplication.testutil

import com.project.pricetrackerapplication.data.local.db.QuoteDao
import com.project.pricetrackerapplication.data.local.db.QuoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeQuoteDao : QuoteDao {
    private val quotes = MutableStateFlow<List<QuoteEntity>>(emptyList())

    override fun observeQuotes(): Flow<List<QuoteEntity>> = quotes

    override fun observeSymbol(symbol: String): Flow<QuoteEntity?> {
        return quotes.map { entities ->
            entities.firstOrNull { it.symbol == symbol }
        }
    }

    override suspend fun getQuotes(): List<QuoteEntity> = quotes.value

    override suspend fun getQuote(symbol: String): QuoteEntity? {
        return quotes.value.firstOrNull { it.symbol == symbol }
    }

    override suspend fun countQuotes(): Int = quotes.value.size

    override suspend fun upsertQuotes(quotes: List<QuoteEntity>) {
        this.quotes.value = merge(quotes)
    }

    override suspend fun upsertQuote(quote: QuoteEntity) {
        quotes.value = merge(listOf(quote))
    }

    override suspend fun clearQuotes() {
        quotes.value = emptyList()
    }

    private fun merge(updatedQuotes: List<QuoteEntity>): List<QuoteEntity> {
        val currentBySymbol = quotes.value.associateBy { it.symbol }.toMutableMap()
        updatedQuotes.forEach { quote ->
            currentBySymbol[quote.symbol] = quote
        }
        return currentBySymbol.values.sortedByDescending { it.currentPrice }
    }
}
