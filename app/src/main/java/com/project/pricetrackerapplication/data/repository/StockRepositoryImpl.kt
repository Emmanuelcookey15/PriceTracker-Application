package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.remote.StockTickerSocketClient
import com.project.pricetrackerapplication.domain.model.StockPrice
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class StockRepositoryImpl(
    private val socketClient: StockTickerSocketClient
) : StockRepository {
    override fun observeTicker(symbol: String): Flow<StockPrice> = flow {
        socketClient.client()

        emit(
            StockPrice(
                symbol = symbol,
                price = 0.0,
                changePercent = 0.0
            )
        )
    }
}
