package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.QuoteSeeder
import com.project.pricetrackerapplication.data.local.QuoteSimulator
import com.project.pricetrackerapplication.data.local.SymbolMetadataDataSource
import com.project.pricetrackerapplication.data.local.db.QuoteDao
import com.project.pricetrackerapplication.data.local.db.QuoteEntity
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
import kotlinx.coroutines.launch

class QuoteStore(
    private val scope: CoroutineScope,
    private val quoteDao: QuoteDao,
    private val symbolMetadataDataSource: SymbolMetadataDataSource,
    private val quoteSimulator: QuoteSimulator,
    private val quoteSeeder: QuoteSeeder
) {
    init {
        scope.launch {
            ensureSeeded()
        }
    }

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

    fun getSymbolDescription(symbol: String): String {
        return symbolMetadataDataSource.getDescription(symbol)
    }

    suspend fun currentQuotes(): List<StockQuote> {
        return quoteDao.getQuotes().map { quoteEntity ->
            quoteEntity.toDomain()
        }
    }

    suspend fun applySocketUpdate(message: QuoteUpdate) {
        val normalizedSymbol = message.symbol.uppercase()
        val updatedPrice = BigDecimal.valueOf(message.price)
        val existingQuote = quoteDao.getQuote(normalizedSymbol) ?: return

        quoteDao.upsertQuote(
            existingQuote.copy(
                currentPrice = updatedPrice.toPlainString(),
                previousPrice = existingQuote.currentPrice,
                direction = priceDirection(
                    currentPrice = updatedPrice,
                    previousPrice = BigDecimal(existingQuote.currentPrice)
                ).name,
                description = symbolMetadataDataSource.getDescription(message.symbol)
            )
        )
    }

    suspend fun ensureSeeded() {
        if (quoteDao.countQuotes() > 0) return

        quoteDao.upsertQuotes(
            quoteSeeder.seedSymbols().map { stockSymbol ->
                val initialPrice = quoteSimulator.initialPrice()
                QuoteEntity(
                    symbol = stockSymbol.ticker.uppercase(),
                    symbolDescription = stockSymbol.description,
                    currentPrice = initialPrice.toPlainString(),
                    previousPrice = initialPrice.toPlainString(),
                    direction = PriceDirection.UNCHANGED.name,
                    description = symbolMetadataDataSource.getDescription(stockSymbol.ticker)
                )
            }
        )
    }

    private fun QuoteEntity.toDomain(): StockQuote {
        return StockQuote(
            symbol = StockSymbol(
                ticker = symbol,
                description = symbolDescription
            ),
            currentPrice = BigDecimal(currentPrice),
            previousPrice = BigDecimal(previousPrice),
            direction = PriceDirection.valueOf(direction),
            description = description,
            flashDirection = null
        )
    }

    private fun StockQuote.toEntity(): QuoteEntity {
        return QuoteEntity(
            symbol = symbol.ticker.uppercase(),
            symbolDescription = symbol.description,
            currentPrice = currentPrice.toPlainString(),
            previousPrice = previousPrice.toPlainString(),
            direction = direction.name,
            description = description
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

    private fun priceDirection(
        currentPrice: BigDecimal,
        previousPrice: BigDecimal
    ): PriceDirection = when {
        currentPrice > previousPrice -> PriceDirection.UP
        currentPrice < previousPrice -> PriceDirection.DOWN
        else -> PriceDirection.UNCHANGED
    }
}
