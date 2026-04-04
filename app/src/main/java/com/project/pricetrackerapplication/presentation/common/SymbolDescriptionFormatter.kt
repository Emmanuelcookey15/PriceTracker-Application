package com.project.pricetrackerapplication.presentation.common

fun generatedSymbolDescription(symbol: String): String {
    val normalizedSymbol = symbol.trim().uppercase()
    return "$normalizedSymbol is being tracked in the live market feed. " +
        "The current backend payload does not include company profile details, " +
        "so this generated description is shown as a fallback."
}
