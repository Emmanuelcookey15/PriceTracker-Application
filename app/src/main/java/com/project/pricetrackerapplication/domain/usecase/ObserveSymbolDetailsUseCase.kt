package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveSymbolDetailsUseCase(
    private val stockRepository: StockRepository
) {
    operator fun invoke(symbol: String): Flow<SymbolDetailsData> {
        val fallbackDescription = stockRepository.getSymbolDescription(symbol)
        return stockRepository.observeSymbol(symbol).map { quote ->
            SymbolDetailsData(
                symbol = symbol,
                quote = quote,
                fallbackDescription = fallbackDescription
            )
        }
    }

    fun initial(symbol: String): SymbolDetailsData = SymbolDetailsData(
        symbol = symbol,
        quote = null,
        fallbackDescription = stockRepository.getSymbolDescription(symbol)
    )
}

data class SymbolDetailsData(
    val symbol: String,
    val quote: StockQuote?,
    val fallbackDescription: String
)
