package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import java.math.BigDecimal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedFlashController(
    private val scope: CoroutineScope
) {
    private val previousPrices = mutableMapOf<String, BigDecimal>()
    private val resetJobs = mutableMapOf<String, Job>()
    private val _flashDirections = MutableStateFlow<Map<String, PriceDirection?>>(emptyMap())

    val flashDirections: StateFlow<Map<String, PriceDirection?>> = _flashDirections.asStateFlow()

    fun onQuotesUpdated(quotes: List<StockQuote>) {
        quotes.forEach { quote ->
            val symbol = quote.symbol.ticker
            val previousPrice = previousPrices[symbol]
            previousPrices[symbol] = quote.currentPrice

            if (previousPrice == null) return@forEach

            val flashDirection = when {
                quote.currentPrice > previousPrice -> PriceDirection.UP
                quote.currentPrice < previousPrice -> PriceDirection.DOWN
                else -> null
            }

            if (flashDirection != null) {
                scheduleFlashReset(symbol, flashDirection)
            }
        }
    }

    fun clearAll() {
        resetJobs.values.forEach(Job::cancel)
        resetJobs.clear()
        previousPrices.clear()
        _flashDirections.value = emptyMap()
    }

    private fun scheduleFlashReset(
        symbol: String,
        flashDirection: PriceDirection
    ) {
        resetJobs.remove(symbol)?.cancel()
        _flashDirections.update { currentDirections ->
            currentDirections + (symbol to flashDirection)
        }
        resetJobs[symbol] = scope.launch {
            delay(FLASH_DURATION_MS)
            _flashDirections.update { currentDirections ->
                currentDirections - symbol
            }
            resetJobs.remove(symbol)
        }
    }

    private companion object {
        const val FLASH_DURATION_MS = 1_000L
    }
}
