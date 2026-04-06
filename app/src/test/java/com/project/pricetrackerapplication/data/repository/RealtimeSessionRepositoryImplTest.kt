package com.project.pricetrackerapplication.data.repository

import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketEvent
import com.project.pricetrackerapplication.data.realtime.RealtimeConnectionController
import com.project.pricetrackerapplication.data.realtime.RealtimeFeedPublisher
import com.project.pricetrackerapplication.data.realtime.RealtimeQuoteIngestor
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.testutil.FakeQuoteDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeSessionRepositoryImplTest {

    @Test
    fun collect_realtime_events_persists_received_quotes() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val quoteLocalStore = createQuoteLocalStore(backgroundScope)
        val repository = createRepository(
            webSocketClient = webSocketClient,
            quoteLocalStore = quoteLocalStore,
            feedPublisher = FakeRealtimeFeedPublisher()
        )

        val collectJob = launch {
            repository.collectRealtimeEvents()
        }
        runCurrent()

        webSocketClient.emit(
            SocketEvent.QuoteReceived(
                update = RealtimeQuoteUpdate(symbol = "AAPL", price = 123.45, timestamp = 1L)
            )
        )
        advanceUntilIdle()

        val quote = quoteLocalStore.getQuote("AAPL")
        assertEquals("AAPL", quote?.symbol?.ticker)
        assertEquals("123.45", quote?.currentPrice?.toPlainString())

        collectJob.cancel()
    }

    @Test
    fun publish_realtime_updates_delegates_to_feed_publisher() = runTest {
        val feedPublisher = FakeRealtimeFeedPublisher()
        val repository = createRepository(
            webSocketClient = FakePriceWebSocketClient(),
            quoteLocalStore = createQuoteLocalStore(backgroundScope),
            feedPublisher = feedPublisher
        )

        repository.publishRealtimeUpdates()

        assertEquals(1, feedPublisher.publishCallCount)
    }

    @Test
    fun disconnect_realtime_session_disconnects_transport() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = createRepository(
            webSocketClient = webSocketClient,
            quoteLocalStore = createQuoteLocalStore(backgroundScope),
            feedPublisher = FakeRealtimeFeedPublisher()
        )

        repository.disconnectRealtimeSession()

        assertEquals(1, webSocketClient.disconnectCallCount)
    }

    @Test
    fun reset_realtime_session_clears_ingestor_state_and_resets_feed_publisher() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val feedPublisher = FakeRealtimeFeedPublisher()
        val quoteLocalStore = createQuoteLocalStore(backgroundScope)
        val repository = createRepository(
            webSocketClient = webSocketClient,
            quoteLocalStore = quoteLocalStore,
            feedPublisher = feedPublisher
        )

        val collectJob = launch {
            repository.collectRealtimeEvents()
        }
        runCurrent()

        webSocketClient.emit(
            SocketEvent.RecoverableFailure(
                error = StockFeedError.Recoverable("Temporary issue")
            )
        )
        webSocketClient.emit(
            SocketEvent.QuoteReceived(
                update = RealtimeQuoteUpdate(symbol = "AAPL", price = 123.45, timestamp = 1L)
            )
        )
        advanceUntilIdle()
        assertTrue(repository.hasReceivedData.value)
        assertNull(repository.lastError.value)

        webSocketClient.emit(
            SocketEvent.RecoverableFailure(
                error = StockFeedError.Recoverable("Temporary issue")
            )
        )
        advanceUntilIdle()
        assertTrue(repository.lastError.value is StockFeedError.Recoverable)

        repository.resetRealtimeSession()

        assertEquals(1, feedPublisher.resetCallCount)
        assertEquals(false, repository.hasReceivedData.value)
        assertNull(repository.lastError.value)

        collectJob.cancel()
    }

    private fun createRepository(
        webSocketClient: FakePriceWebSocketClient,
        quoteLocalStore: QuoteLocalStore,
        feedPublisher: FakeRealtimeFeedPublisher
    ): RealtimeSessionRepositoryImpl {
        return RealtimeSessionRepositoryImpl(
            realtimeConnectionController = RealtimeConnectionController(webSocketClient),
            realtimeQuoteIngestor = RealtimeQuoteIngestor(
                priceWebSocketClient = webSocketClient,
                quoteLocalStore = quoteLocalStore
            ),
            realtimeFeedPublisher = feedPublisher
        )
    }

    private fun createQuoteLocalStore(scope: CoroutineScope): QuoteLocalStore {
        return QuoteLocalStore(
            scope = scope,
            quoteDao = FakeQuoteDao()
        )
    }
}

private class FakeRealtimeFeedPublisher : RealtimeFeedPublisher {
    var publishCallCount: Int = 0
        private set
    var resetCallCount: Int = 0
        private set

    override suspend fun publish() {
        publishCallCount += 1
    }

    override fun reset() {
        resetCallCount += 1
    }
}

private class FakePriceWebSocketClient : PriceWebSocketClient {
    private val eventFlow = MutableSharedFlow<SocketEvent>(replay = 1, extraBufferCapacity = 4)
    private val statusFlow = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)

    var disconnectCallCount: Int = 0
        private set

    override val connectionStatus: StateFlow<ConnectionStatus> = statusFlow
    override val events: Flow<SocketEvent> = eventFlow

    override suspend fun runConnectionLoop() {
        statusFlow.value = ConnectionStatus.Connected
    }

    override suspend fun send(message: String) = Unit

    override suspend fun disconnect() {
        disconnectCallCount += 1
        statusFlow.value = ConnectionStatus.Disconnected
    }

    suspend fun emit(event: SocketEvent) {
        eventFlow.emit(event)
    }
}
