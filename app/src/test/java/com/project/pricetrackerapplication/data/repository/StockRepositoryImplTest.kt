package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.PriceGenerator
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketPriceMessage
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StockRepositoryImplTest {

    @Test
    fun quotes_are_sorted_by_descending_price_after_update() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()
        val targetSymbol = repository.quotes.value.last().symbol.ticker

        webSocketClient.emitIncoming(
            SocketPriceMessage(
                symbol = targetSymbol,
                price = 9_999.99,
                timestamp = 1L
            )
        )
        advanceUntilIdle()

        val updatedQuotes = repository.quotes.value
        assertEquals(targetSymbol, updatedQuotes.first().symbol.ticker)
        assertTrue(
            updatedQuotes.zipWithNext().all { (first, second) ->
                first.currentPrice >= second.currentPrice
            }
        )
    }

    @Test
    fun price_direction_updates_for_increase_and_decrease() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()
        val originalQuote = repository.quotes.value.first()

        webSocketClient.emitIncoming(
            SocketPriceMessage(
                symbol = originalQuote.symbol.ticker,
                price = originalQuote.currentPrice.toDouble() + 10.0,
                timestamp = 1L
            )
        )
        advanceUntilIdle()

        val increasedQuote = repository.quotes.value.first { it.symbol.ticker == originalQuote.symbol.ticker }
        assertEquals(PriceDirection.UP, increasedQuote.direction)
        assertEquals(originalQuote.currentPrice, increasedQuote.previousPrice)

        webSocketClient.emitIncoming(
            SocketPriceMessage(
                symbol = originalQuote.symbol.ticker,
                price = increasedQuote.currentPrice.toDouble() - 20.0,
                timestamp = 2L
            )
        )
        advanceUntilIdle()

        val decreasedQuote = repository.quotes.value.first { it.symbol.ticker == originalQuote.symbol.ticker }
        assertEquals(PriceDirection.DOWN, decreasedQuote.direction)
        assertEquals(increasedQuote.currentPrice, decreasedQuote.previousPrice)
    }

    @Test
    fun start_feed_prevents_duplicate_jobs() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()
        repository.startFeed()
        runCurrent()

        assertEquals(1, webSocketClient.connectCallCount)
        assertEquals(25, webSocketClient.sentMessages.size)
    }

    @Test
    fun stop_feed_cancels_the_loop() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()
        val sentBeforeStop = webSocketClient.sentMessages.size

        repository.stopFeed()
        advanceTimeBy(5_000L)
        advanceUntilIdle()

        assertEquals(sentBeforeStop, webSocketClient.sentMessages.size)
        assertEquals(1, webSocketClient.disconnectCallCount)
        assertEquals(false, repository.isFeedRunning.value)
    }

    private fun createRepository(
        externalScope: CoroutineScope,
        webSocketClient: FakePriceWebSocketClient
    ): StockRepositoryImpl {
        return StockRepositoryImpl(
            externalScope = externalScope,
            stockDescriptionProvider = StockDescriptionProvider,
            priceGenerator = PriceGenerator,
            priceWebSocketClient = webSocketClient
        )
    }
}

private class FakePriceWebSocketClient : PriceWebSocketClient {
    private val incomingFlow = MutableSharedFlow<SocketPriceMessage>()
    private val statusFlow = MutableStateFlow(ConnectionStatus.DISCONNECTED)

    val sentMessages = mutableListOf<SocketPriceMessage>()
    var connectCallCount: Int = 0
        private set
    var disconnectCallCount: Int = 0
        private set

    override val connectionStatus: StateFlow<ConnectionStatus> = statusFlow
    override val incomingMessages: Flow<SocketPriceMessage> = incomingFlow

    override suspend fun connect() {
        connectCallCount += 1
        statusFlow.value = ConnectionStatus.CONNECTED
    }

    override suspend fun send(message: SocketPriceMessage) {
        sentMessages += message
    }

    override suspend fun disconnect() {
        disconnectCallCount += 1
        statusFlow.value = ConnectionStatus.DISCONNECTED
    }

    suspend fun emitIncoming(message: SocketPriceMessage) {
        incomingFlow.emit(message)
    }
}
