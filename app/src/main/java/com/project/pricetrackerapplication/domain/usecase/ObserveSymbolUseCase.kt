package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow

class ObserveSymbolUseCase(
    private val stockRepository: StockRepository
) {
    operator fun invoke(symbol: String): Flow<StockQuote?> {
        return stockRepository.observeSymbol(symbol)
    }
}
