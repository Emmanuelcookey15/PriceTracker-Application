package com.project.pricetrackerapplication.data.realtime.simulation

import com.project.pricetrackerapplication.data.realtime.RealtimeConnectionController
import com.project.pricetrackerapplication.data.realtime.RealtimeFeedPublisher
import com.project.pricetrackerapplication.data.realtime.config.RealtimeFeedConfig
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketPriceMessageDto
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SimulatedPriceFeedPublisher(
    private val realtimeConnectionController: RealtimeConnectionController,
    private val priceWebSocketClient: PriceWebSocketClient,
    private val json: Json,
    private val realtimeFeedConfig: RealtimeFeedConfig
) : RealtimeFeedPublisher {
    private val generatedPrices = mutableMapOf<String, Double>()

    override fun reset() {
        generatedPrices.clear()
    }

    override suspend fun publish() {
        val coroutineContext = currentCoroutineContext()
        while (coroutineContext.isActive) {
            if (realtimeConnectionController.connectionStatus.value is ConnectionStatus.Connected) {
                simulatedTrackedSymbols.forEach { symbol ->
                    val update = RealtimeQuoteUpdate(
                        symbol = symbol,
                        price = nextPrice(symbol),
                        timestamp = System.currentTimeMillis()
                    )
                    val payload = json.encodeToString(
                        SocketPriceMessageDto(
                            symbol = update.symbol,
                            price = update.price,
                            timestamp = update.timestamp,
                            description = null
                        )
                    )
                    priceWebSocketClient.send(payload)
                }
            }

            delay(realtimeFeedConfig.feedIntervalMs)
        }
    }

    private fun nextPrice(symbol: String): Double {
        val previousPrice = generatedPrices[symbol] ?: Random.nextDouble(
            from = INITIAL_PRICE_MIN,
            until = INITIAL_PRICE_MAX
        )
        val delta = Random.nextDouble(
            from = PRICE_DELTA_MIN,
            until = PRICE_DELTA_MAX
        )
        val nextPrice = (previousPrice + delta).coerceAtLeast(MIN_PRICE)
        val roundedPrice = BigDecimal.valueOf(nextPrice)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()

        generatedPrices[symbol] = roundedPrice
        return roundedPrice
    }
    private companion object {
        const val INITIAL_PRICE_MIN = 100.0
        const val INITIAL_PRICE_MAX = 900.0
        const val PRICE_DELTA_MIN = -12.0
        const val PRICE_DELTA_MAX = 12.0
        const val MIN_PRICE = 1.0
    }
}
