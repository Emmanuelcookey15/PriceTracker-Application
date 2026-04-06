package com.project.pricetrackerapplication.data.local.store

import com.project.pricetrackerapplication.data.local.db.QuoteDao
import com.project.pricetrackerapplication.data.local.db.QuoteEntity
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import java.math.BigDecimal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class QuoteLocalStore(
    private val scope: CoroutineScope,
    private val quoteDao: QuoteDao
) {

    val quotes: StateFlow<List<StockQuote>> = quoteDao.observeQuotes()
        .map { quoteEntities ->
            quoteEntities.map { quoteEntity ->
                quoteEntity.toDomain()
            }
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun observeSymbol(symbol: String): Flow<StockQuote?> {
        val normalizedSymbol = symbol.uppercase()
        return quoteDao.observeSymbol(normalizedSymbol).map { quoteEntity ->
            quoteEntity?.toDomain()
        }
    }

    suspend fun currentQuotes(): List<StockQuote> {
        return quoteDao.getQuotes().map { quoteEntity ->
            quoteEntity.toDomain()
        }
    }

    suspend fun upsertRealtimeQuote(update: RealtimeQuoteUpdate) {
        val normalizedSymbol = update.symbol.uppercase()
        val existingQuote = quoteDao.getQuote(normalizedSymbol)
        val currentPrice = update.price
        val previousPrice = existingQuote?.currentPrice ?: currentPrice

        quoteDao.upsertQuote(
            QuoteEntity(
                symbol = normalizedSymbol,
                currentPrice = currentPrice,
                previousPrice = previousPrice,
                direction = priceDirection(
                    currentPrice = BigDecimal.valueOf(currentPrice),
                    previousPrice = BigDecimal.valueOf(previousPrice)
                ).name,
                description = update.description,
                timestamp = update.timestamp
            )
        )
    }

    private fun QuoteEntity.toDomain(): StockQuote {
        return StockQuote(
            symbol = StockSymbol(
                ticker = symbol
            ),
            currentPrice = BigDecimal.valueOf(currentPrice),
            previousPrice = BigDecimal.valueOf(previousPrice),
            direction = PriceDirection.valueOf(direction),
            description = description,
            timestamp = timestamp
        )
    }

    private fun StockQuote.toEntity(): QuoteEntity {
        return QuoteEntity(
            symbol = symbol.ticker.uppercase(),
            currentPrice = currentPrice.toDouble(),
            previousPrice = previousPrice.toDouble(),
            direction = direction.name,
            description = description,
            timestamp = timestamp
        )
    }

    suspend fun upsertQuote(quote: StockQuote) {
        quoteDao.upsertQuote(quote.toEntity())
    }

    suspend fun upsertQuotes(quotes: List<StockQuote>) {
        quoteDao.upsertQuotes(quotes.map { it.toEntity() })
    }

    suspend fun getQuote(symbol: String): StockQuote? {
        return quoteDao.getQuote(symbol.uppercase())?.toDomain()
    }

    suspend fun clear() {
        quoteDao.clearQuotes()
    }

    private fun priceDirection(
        currentPrice: BigDecimal,
        previousPrice: BigDecimal
    ): PriceDirection = when {
        currentPrice > previousPrice -> PriceDirection.UP
        currentPrice < previousPrice -> PriceDirection.DOWN
        else -> PriceDirection.UNCHANGED
    }
}
