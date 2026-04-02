package com.project.pricetrackerapplication.presentation.tracker

data class TrackerUiState(
    val symbol: String = DEFAULT_SYMBOL,
    val priceText: String = "--",
    val changeText: String = "--"
) {
    companion object {
        const val DEFAULT_SYMBOL = "AAPL"
    }
}
