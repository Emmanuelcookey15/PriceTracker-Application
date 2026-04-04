package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketPriceMessageDto
import com.project.pricetrackerapplication.data.remote.SocketEvent
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockFeedError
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
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalCoroutinesApi::class)
class StockRepositoryImplTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun quote_local_data_source_keeps_quotes_sorted_by_descending_price() = runTest {
        val quoteLocalDataSource = createQuoteLocalDataSource(backgroundScope)

        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "AAPL", price = 100.0, timestamp = 1L))
        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "MSFT", price = 320.0, timestamp = 2L))
        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "NVDA", price = 280.0, timestamp = 3L))
        advanceUntilIdle()

        val quotes = quoteLocalDataSource.currentQuotes()
        assertEquals(listOf("MSFT", "NVDA", "AAPL"), quotes.map { it.symbol.ticker })
    }

    @Test
    fun quote_local_data_source_updates_price_direction_from_previous_value() = runTest {
        val quoteLocalDataSource = createQuoteLocalDataSource(backgroundScope)

        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "AAPL", price = 100.0, timestamp = 1L))
        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "AAPL", price = 120.0, timestamp = 2L))
        advanceUntilIdle()

        val increasedQuote = quoteLocalDataSource.getQuote("AAPL")!!
        assertEquals(PriceDirection.UP, increasedQuote.direction)
        assertEquals("100.0", increasedQuote.previousPrice.toPlainString())

        quoteLocalDataSource.upsertLiveQuote(LiveQuoteUpdate(symbol = "AAPL", price = 90.0, timestamp = 3L))
        advanceUntilIdle()

        val decreasedQuote = quoteLocalDataSource.getQuote("AAPL")!!
        assertEquals(PriceDirection.DOWN, decreasedQuote.direction)
        assertEquals("120.0", decreasedQuote.previousPrice.toPlainString())
    }

    @Test
    fun start_feed_prevents_duplicate_connections() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        repository.startFeed()
        advanceUntilIdle()

        assertEquals(1, webSocketClient.connectCallCount)
        assertEquals(true, repository.isFeedRunning.value)
    }

    @Test
    fun start_feed_sends_one_update_per_tracked_symbol_every_two_seconds() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()

        assertEquals(25, webSocketClient.sentMessages.size)
        assertEquals(trackedSymbols.toSet(), webSocketClient.sentSymbols(json).toSet())

        advanceTimeBy(2_000L)
        runCurrent()

        assertEquals(50, webSocketClient.sentMessages.size)
    }

    @Test
    fun repository_does_not_update_quotes_until_echoed_message_is_received() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()

        assertEquals(0, repository.quotes.value.size)

        webSocketClient.emit(
            SocketEvent.QuoteReceived(
                update = LiveQuoteUpdate(
                    symbol = "AAPL",
                    price = 123.45,
                    timestamp = 1L
                )
            )
        )
        runCurrent()

        assertEquals(1, repository.quotes.value.size)
        assertEquals("AAPL", repository.quotes.value.single().symbol.ticker)
        assertEquals("123.45", repository.quotes.value.single().currentPrice.toPlainString())
    }

    @Test
    fun reconnect_pauses_sending_while_disconnected_and_resumes_without_duplicate_connection() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()

        assertEquals(1, webSocketClient.connectCallCount)
        assertEquals(25, webSocketClient.sentMessages.size)

        webSocketClient.setConnectionStatus(ConnectionStatus.Disconnected)
        runCurrent()
        advanceTimeBy(2_000L)
        runCurrent()

        assertEquals(25, webSocketClient.sentMessages.size)
        assertEquals(1, webSocketClient.connectCallCount)

        webSocketClient.setConnectionStatus(ConnectionStatus.Connected)
        runCurrent()
        advanceTimeBy(2_000L)
        runCurrent()

        assertEquals(50, webSocketClient.sentMessages.size)
        assertEquals(1, webSocketClient.connectCallCount)
    }

    @Test
    fun recoverable_failure_surfaces_error_and_next_echoed_quote_clears_it_after_reconnect() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()

        repository.startFeed()
        runCurrent()

        webSocketClient.emit(
            SocketEvent.RecoverableFailure(
                error = StockFeedError.Recoverable(
                    message = "Temporary socket interruption."
                )
            )
        )
        runCurrent()

        val recoverableError = repository.lastError.value as StockFeedError.Recoverable
        assertEquals("Temporary socket interruption.", recoverableError.message)

        webSocketClient.setConnectionStatus(ConnectionStatus.Disconnected)
        runCurrent()
        advanceTimeBy(2_000L)
        runCurrent()

        val sentWhileConnected = webSocketClient.sentMessages.size

        webSocketClient.setConnectionStatus(ConnectionStatus.Connected)
        runCurrent()
        advanceTimeBy(2_000L)
        runCurrent()

        assertTrue(webSocketClient.sentMessages.size > sentWhileConnected)
        assertTrue(repository.lastError.value is StockFeedError.Recoverable)

        webSocketClient.emit(
            SocketEvent.QuoteReceived(
                update = LiveQuoteUpdate(
                    symbol = "MSFT",
                    price = 301.25,
                    timestamp = 2L
                )
            )
        )
        runCurrent()

        assertEquals(null, repository.lastError.value)
        assertEquals("MSFT", repository.quotes.value.single().symbol.ticker)
    }

    @Test
    fun stop_feed_disconnects_socket_and_resets_running_state() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(backgroundScope, webSocketClient)
        runCurrent()
        repository.startFeed()
        advanceUntilIdle()

        repository.stopFeed()
        advanceUntilIdle()

        assertEquals(1, webSocketClient.disconnectCallCount)
        assertEquals(false, repository.isFeedRunning.value)
    }

    private fun createRepository(
        scope: CoroutineScope,
        webSocketClient: FakePriceWebSocketClient
    ): StockRepositoryImpl {
        val quoteLocalDataSource = createQuoteLocalDataSource(scope)
        return StockRepositoryImpl(
            quoteLocalDataSource = quoteLocalDataSource,
            realtimeFeedController = RealtimeFeedController(
                scope = scope,
                priceWebSocketClient = webSocketClient,
                quoteLocalDataSource = quoteLocalDataSource,
                json = json
            )
        )
    }

    private fun createQuoteLocalDataSource(scope: CoroutineScope): QuoteLocalDataSource {
        return QuoteLocalDataSource(
            scope = scope,
            quoteDao = FakeQuoteDao()
        )
    }
}

private class FakePriceWebSocketClient : PriceWebSocketClient {
    private val eventFlow = MutableSharedFlow<SocketEvent>(replay = 1, extraBufferCapacity = 4)
    private val statusFlow = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)

    var connectCallCount: Int = 0
        private set
    var disconnectCallCount: Int = 0
        private set
    val sentMessages = mutableListOf<String>()

    override val connectionStatus: StateFlow<ConnectionStatus> = statusFlow
    override val events: Flow<SocketEvent> = eventFlow

    override suspend fun connect() {
        connectCallCount += 1
        statusFlow.value = ConnectionStatus.Connected
    }

    override suspend fun send(message: String) {
        sentMessages += message
    }

    override suspend fun disconnect() {
        disconnectCallCount += 1
        statusFlow.value = ConnectionStatus.Disconnected
    }

    override suspend fun shutdown() = Unit

    suspend fun emit(event: SocketEvent) {
        eventFlow.emit(event)
    }

    fun setConnectionStatus(status: ConnectionStatus) {
        statusFlow.value = status
    }

    fun sentSymbols(json: Json): List<String> {
        return sentMessages.map { payload ->
            json.decodeFromString<SocketPriceMessageDto>(payload).symbol
        }
    }
}
