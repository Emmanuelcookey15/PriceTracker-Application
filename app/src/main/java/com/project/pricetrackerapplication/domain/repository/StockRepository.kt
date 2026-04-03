package com.project.pricetrackerapplication.domain.repository

import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockQuote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface StockRepository {
    val quotes: StateFlow<List<StockQuote>>
    val connectionStatus: StateFlow<ConnectionStatus>
    val isFeedRunning: StateFlow<Boolean>

    fun getSymbolDescription(symbol: String): String

    fun observeSymbol(symbol: String): Flow<StockQuote?>

    suspend fun startFeed()

    suspend fun stopFeed()
}
