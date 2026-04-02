package com.project.pricetrackerapplication.domain.repository

import com.project.pricetrackerapplication.domain.model.StockPrice
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun observeTicker(symbol: String): Flow<StockPrice>
}
