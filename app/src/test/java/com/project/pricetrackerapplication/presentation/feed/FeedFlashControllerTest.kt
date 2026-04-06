package com.project.pricetrackerapplication.presentation.feed

import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.testutil.stockQuote
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedFlashControllerTest {

    @Test
    fun price_increase_flashes_green_state_and_clears_after_one_second() = runTest {
        val controller = FeedFlashController(scope = backgroundScope)

        controller.onQuotesUpdated(
            listOf(stockQuote(symbol = "AAPL", currentPrice = "100.00", previousPrice = "100.00"))
        )
        controller.onQuotesUpdated(
            listOf(stockQuote(symbol = "AAPL", currentPrice = "110.00", previousPrice = "100.00"))
        )

        assertEquals(PriceDirection.UP, controller.flashDirections.value["AAPL"])

        advanceTimeBy(999)
        runCurrent()
        assertEquals(PriceDirection.UP, controller.flashDirections.value["AAPL"])

        advanceTimeBy(1)
        runCurrent()
        assertNull(controller.flashDirections.value["AAPL"])
    }

    @Test
    fun price_decrease_flashes_red_state_and_clears_after_one_second() = runTest {
        val controller = FeedFlashController(scope = backgroundScope)

        controller.onQuotesUpdated(
            listOf(stockQuote(symbol = "AAPL", currentPrice = "100.00", previousPrice = "100.00"))
        )
        controller.onQuotesUpdated(
            listOf(stockQuote(symbol = "AAPL", currentPrice = "90.00", previousPrice = "100.00"))
        )

        assertEquals(PriceDirection.DOWN, controller.flashDirections.value["AAPL"])

        advanceTimeBy(1_000)
        runCurrent()
        assertNull(controller.flashDirections.value["AAPL"])
    }
}
