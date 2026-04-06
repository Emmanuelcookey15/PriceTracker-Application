package com.project.pricetrackerapplication.domain.usecase

import com.project.pricetrackerapplication.domain.repository.StockRepository

class ClearQuotesUseCase(
    private val stockRepository: StockRepository
) {
    suspend operator fun invoke() {
        stockRepository.clearQuotes()
    }
}
