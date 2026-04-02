package com.project.pricetrackerapplication.domain.repository

import com.project.pricetrackerapplication.domain.model.StockQuote
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeTicker(symbol: String): Flow<StockQuote>
}
