package com.project.pricetrackerapplication.data.local

import java.math.BigDecimal

interface QuoteSimulator {
    fun initialPrice(): BigDecimal
    fun nextPrice(currentPrice: BigDecimal): BigDecimal
}
