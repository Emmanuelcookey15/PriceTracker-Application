package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.SimulatedPriceGenerator
import com.project.pricetrackerapplication.data.local.StaticSymbolMetadataDataSource
import com.project.pricetrackerapplication.data.local.StockSeedDataProvider
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.testutil.FakeQuoteDao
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
class RealtimeQuoteRepositoryTest {

    @Test
    fun quotes_are_sorted_by_descending_price_after_update() = runTest {
        val quoteStore = createQuoteStore(backgroundScope)
        runCurrent()
        val targetSymbol = quoteStore.currentQuotes().minBy { it.currentPrice }.symbol.ticker

        quoteStore.applySocketUpdate(
            QuoteUpdate(
                symbol = targetSymbol,
                price = 9_999.99,
                timestamp = 1L
            )
        )
        runCurrent()

        val updatedQuotes = quoteStore.currentQuotes().sortedByDescending { it.currentPrice }
        assertEquals(targetSymbol, updatedQuotes.first().symbol.ticker)
        assertTrue(
            updatedQuotes.zipWithNext().all { (first, second) ->
                first.currentPrice >= second.currentPrice
            }
        )
    }

    @Test
    fun price_direction_updates_for_increase_and_decrease() = runTest {
        val quoteStore = createQuoteStore(backgroundScope)
        runCurrent()
        val originalQuote = quoteStore.currentQuotes().maxBy { it.currentPrice }

        quoteStore.applySocketUpdate(
            QuoteUpdate(
                symbol = originalQuote.symbol.ticker,
                price = originalQuote.currentPrice.toDouble() + 10.0,
                timestamp = 1L
            )
        )
        runCurrent()

        val increasedQuote = quoteStore.currentQuotes().first { it.symbol.ticker == originalQuote.symbol.ticker }
        assertEquals(PriceDirection.UP, increasedQuote.direction)
        assertEquals(originalQuote.currentPrice, increasedQuote.previousPrice)

        quoteStore.applySocketUpdate(
            QuoteUpdate(
                symbol = originalQuote.symbol.ticker,
                price = increasedQuote.currentPrice.toDouble() - 20.0,
                timestamp = 2L
            )
        )
        runCurrent()

        val decreasedQuote = quoteStore.currentQuotes().first { it.symbol.ticker == originalQuote.symbol.ticker }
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
    ): RealtimeQuoteRepository {
        val quoteSimulator = SimulatedPriceGenerator()
        val quoteStore = createQuoteStore(externalScope, quoteSimulator)

        return RealtimeQuoteRepository(
            quoteStore = quoteStore,
            feedSessionController = FeedSessionController(
                scope = externalScope,
                priceWebSocketClient = webSocketClient,
                quoteSimulator = quoteSimulator,
                quoteStore = quoteStore
            )
        )
    }

    private fun createQuoteStore(
        externalScope: CoroutineScope,
        quoteSimulator: SimulatedPriceGenerator = SimulatedPriceGenerator()
    ): QuoteStore {
        val symbolMetadataDataSource = StaticSymbolMetadataDataSource()
        return QuoteStore(
            scope = externalScope,
            quoteDao = FakeQuoteDao(),
            symbolMetadataDataSource = symbolMetadataDataSource,
            quoteSimulator = quoteSimulator,
            quoteSeeder = StockSeedDataProvider(symbolMetadataDataSource = symbolMetadataDataSource)
        )
    }
}

private class FakePriceWebSocketClient : PriceWebSocketClient {
    private val incomingFlow = MutableSharedFlow<QuoteUpdate>(extraBufferCapacity = 1)
    private val statusFlow = MutableStateFlow(ConnectionStatus.DISCONNECTED)

    val sentMessages = mutableListOf<QuoteUpdate>()
    var connectCallCount: Int = 0
        private set
    var disconnectCallCount: Int = 0
        private set

    override val connectionStatus: StateFlow<ConnectionStatus> = statusFlow
    override val incomingMessages: Flow<QuoteUpdate> = incomingFlow

    override suspend fun connect() {
        connectCallCount += 1
        statusFlow.value = ConnectionStatus.CONNECTED
    }

    override suspend fun send(message: QuoteUpdate) {
        sentMessages += message
    }

    override suspend fun disconnect() {
        disconnectCallCount += 1
        statusFlow.value = ConnectionStatus.DISCONNECTED
    }

    override suspend fun shutdown() = Unit

    suspend fun emitIncoming(message: QuoteUpdate) {
        incomingFlow.emit(message)
    }
}
