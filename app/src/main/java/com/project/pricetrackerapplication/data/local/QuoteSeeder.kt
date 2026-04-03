package com.project.pricetrackerapplication.data.local

import com.project.pricetrackerapplication.domain.model.StockSymbol

interface QuoteSeeder {
    fun seedSymbols(): List<StockSymbol>
}
