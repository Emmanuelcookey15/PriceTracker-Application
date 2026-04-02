package com.project.pricetrackerapplication.data.local

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

object PriceGenerator {

    fun initialPrice(): BigDecimal {
        val value = Random.nextDouble(from = 90.0, until = 950.0)
        return value.toScaledPrice()
    }

    fun nextPrice(currentPrice: BigDecimal): BigDecimal {
        val delta = Random.nextDouble(from = -12.0, until = 12.0)
        val updated = currentPrice.toDouble() + delta
        val bounded = updated.coerceAtLeast(1.0)
        return bounded.toScaledPrice()
    }

    private fun Double.toScaledPrice(): BigDecimal = BigDecimal.valueOf(this)
        .setScale(2, RoundingMode.HALF_UP)
}
