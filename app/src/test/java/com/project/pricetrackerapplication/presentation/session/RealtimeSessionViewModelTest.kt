package com.project.pricetrackerapplication.presentation.session

import com.project.pricetrackerapplication.data.local.store.QuoteLocalStore
import com.project.pricetrackerapplication.data.remote.PriceWebSocketClient
import com.project.pricetrackerapplication.data.remote.SocketEvent
import com.project.pricetrackerapplication.data.remote.SocketPriceMessageDto
import com.project.pricetrackerapplication.data.realtime.RealtimeConnectionController
import com.project.pricetrackerapplication.data.realtime.RealtimeQuoteIngestor
import com.project.pricetrackerapplication.data.realtime.config.RealtimeFeedConfig
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.data.realtime.simulation.SimulatedPriceFeedPublisher
import com.project.pricetrackerapplication.data.repository.RealtimeSessionRepositoryImpl
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import com.project.pricetrackerapplication.domain.usecase.ClearQuotesUseCase
import com.project.pricetrackerapplication.domain.usecase.RealtimeSessionUseCase
import com.project.pricetrackerapplication.testutil.FakeQuoteDao
import com.project.pricetrackerapplication.testutil.FakeStockRepository
import com.project.pricetrackerapplication.testutil.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeSessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun start_feed_clears_quotes_and_sends_updates() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = FakeStockRepository()
        val viewModel = createViewModel(
            scope = backgroundScope,
            repository = repository,
            webSocketClient = webSocketClient
        )

        viewModel.startFeed()
        runCurrent()

        assertEquals(1, repository.clearQuotesCallCount)
        assertEquals(true, viewModel.state.value.isFeedRunning)
        assertEquals(25, webSocketClient.sentMessages.size)
        assertEquals(25, webSocketClient.sentSymbols(json).distinct().size)

        viewModel.stopFeed()
        advanceUntilIdle()
    }

    @Test
    fun received_quote_updates_session_state() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = FakeStockRepository()
        val viewModel = createViewModel(
            scope = backgroundScope,
            repository = repository,
            webSocketClient = webSocketClient
        )

        viewModel.startFeed()
        runCurrent()

        webSocketClient.emit(
            SocketEvent.QuoteReceived(
                update = RealtimeQuoteUpdate(
                    symbol = "AAPL",
                    price = 123.45,
                    timestamp = 1L
                )
            )
        )
        runCurrent()

        assertEquals(true, viewModel.state.value.hasReceivedData)
        assertEquals(null, viewModel.state.value.lastError)

        viewModel.stopFeed()
        advanceUntilIdle()
    }

    @Test
    fun stop_feed_disconnects_socket_and_resets_running_state() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = FakeStockRepository()
        val viewModel = createViewModel(
            scope = backgroundScope,
            repository = repository,
            webSocketClient = webSocketClient
        )

        viewModel.startFeed()
        runCurrent()

        viewModel.stopFeed()
        advanceUntilIdle()

        assertEquals(1, webSocketClient.disconnectCallCount)
        assertEquals(false, viewModel.state.value.isFeedRunning)
    }

    @Test
    fun fatal_failure_stops_feed_and_preserves_error() = runTest {
        val webSocketClient = FakePriceWebSocketClient()
        val repository = FakeStockRepository()
        val viewModel = createViewModel(
            scope = backgroundScope,
            repository = repository,
            webSocketClient = webSocketClient
        )

        viewModel.startFeed()
        runCurrent()

        webSocketClient.emit(
            SocketEvent.FatalFailure(
                error = StockFeedError.Fatal("Boom")
            )
        )
        runCurrent()

        assertEquals(false, viewModel.state.value.isFeedRunning)
        assertTrue(viewModel.state.value.lastError is StockFeedError.Fatal)

        viewModel.stopFeed()
        advanceUntilIdle()
    }

    private fun createViewModel(
        scope: CoroutineScope,
        repository: FakeStockRepository,
        webSocketClient: FakePriceWebSocketClient
    ): RealtimeSessionViewModel {
        val quoteLocalStore = QuoteLocalStore(
            scope = scope,
            quoteDao = FakeQuoteDao()
        )
        val realtimeConnectionController = RealtimeConnectionController(
            priceWebSocketClient = webSocketClient
        )
        val realtimeSessionRepository = RealtimeSessionRepositoryImpl(
            realtimeConnectionController = realtimeConnectionController,
            realtimeQuoteIngestor = RealtimeQuoteIngestor(
                priceWebSocketClient = webSocketClient,
                quoteLocalStore = quoteLocalStore
            ),
            realtimeFeedPublisher = SimulatedPriceFeedPublisher(
                realtimeConnectionController = realtimeConnectionController,
                priceWebSocketClient = webSocketClient,
                json = json,
                realtimeFeedConfig = RealtimeFeedConfig()
            )
        )

        return RealtimeSessionViewModel(
            clearQuotesUseCase = ClearQuotesUseCase(repository),
            realtimeSessionUseCase = RealtimeSessionUseCase(realtimeSessionRepository)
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

    override suspend fun runConnectionLoop() {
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

    suspend fun emit(event: SocketEvent) {
        eventFlow.emit(event)
    }

    fun sentSymbols(json: Json): List<String> {
        return sentMessages.map { payload ->
            json.decodeFromString<SocketPriceMessageDto>(payload).symbol
        }
    }
}
