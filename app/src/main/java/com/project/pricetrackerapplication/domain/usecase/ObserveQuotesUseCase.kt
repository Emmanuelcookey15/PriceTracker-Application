package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveQuotesUseCase(
    private val stockRepository: StockRepository
) {
    operator fun invoke(): StateFlow<List<StockQuote>> = stockRepository.quotes
}
