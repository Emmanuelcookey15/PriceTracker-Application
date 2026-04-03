package com.project.pricetrackerapplication.data.local

interface SymbolMetadataDataSource {
    fun getDescription(symbol: String): String
}
