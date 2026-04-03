package com.project.pricetrackerapplication.data.local

class StaticSymbolMetadataDataSource : SymbolMetadataDataSource {

    private val descriptionsBySymbol = mapOf(
        "AAPL" to "Apple Inc.",
        "MSFT" to "Microsoft Corporation",
        "GOOGL" to "Alphabet Inc. Class A",
        "AMZN" to "Amazon.com, Inc.",
        "META" to "Meta Platforms, Inc.",
        "TSLA" to "Tesla, Inc.",
        "NVDA" to "NVIDIA Corporation",
        "AMD" to "Advanced Micro Devices, Inc.",
        "NFLX" to "Netflix, Inc.",
        "INTC" to "Intel Corporation",
        "ORCL" to "Oracle Corporation",
        "CRM" to "Salesforce, Inc.",
        "ADBE" to "Adobe Inc.",
        "PYPL" to "PayPal Holdings, Inc.",
        "UBER" to "Uber Technologies, Inc.",
        "SHOP" to "Shopify Inc.",
        "SQ" to "Block, Inc.",
        "JPM" to "JPMorgan Chase & Co.",
        "BAC" to "Bank of America Corporation",
        "GS" to "Goldman Sachs Group, Inc.",
        "WMT" to "Walmart Inc.",
        "COST" to "Costco Wholesale Corporation",
        "KO" to "Coca-Cola Company",
        "PEP" to "PepsiCo, Inc.",
        "DIS" to "Walt Disney Company"
    )

    override fun getDescription(symbol: String): String {
        val normalizedSymbol = symbol.trim().uppercase()
        return descriptionsBySymbol[normalizedSymbol]
            ?: "No company description available for $normalizedSymbol."
    }
}
