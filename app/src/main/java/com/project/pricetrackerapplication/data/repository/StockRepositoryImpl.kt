package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.remote.StockTickerSocketClient
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import com.project.pricetrackerapplication.domain.repository.StockRepository
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class StockRepositoryImpl(
    private val socketClient: StockTickerSocketClient
) : StockRepository {
    override fun observeTicker(symbol: String): Flow<StockQuote> = flow {
        socketClient.client()

        emit(
            StockQuote(
                symbol = StockSymbol(
                    ticker = symbol,
                    description = "$symbol Inc."
                ),
                currentPrice = BigDecimal.ZERO,
                previousPrice = BigDecimal.ZERO,
                direction = PriceDirection.UNCHANGED,
                description = "Placeholder quote until WebSocket feed is connected",
                flashDirection = null
            )
        )
    }
}
