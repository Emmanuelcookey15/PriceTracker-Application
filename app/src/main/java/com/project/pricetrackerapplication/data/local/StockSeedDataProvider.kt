package com.project.pricetrackerapplication.data.local

import com.project.pricetrackerapplication.domain.model.StockSymbol

object StockSeedDataProvider {

    val symbols: List<StockSymbol> = listOf(
        "AAPL",
        "MSFT",
        "GOOGL",
        "AMZN",
        "META",
        "TSLA",
        "NVDA",
        "AMD",
        "NFLX",
        "INTC",
        "ORCL",
        "CRM",
        "ADBE",
        "PYPL",
        "UBER",
        "SHOP",
        "SQ",
        "JPM",
        "BAC",
        "GS",
        "WMT",
        "COST",
        "KO",
        "PEP",
        "DIS"
    ).map { ticker ->
        StockSymbol(
            ticker = ticker,
            description = StockDescriptionProvider.getDescription(ticker)
        )
    }
}
