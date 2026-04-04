package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.data.repository.LiveQuoteUpdate
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class KtorPriceWebSocketClient(
    private val httpClient: HttpClient,
    private val json: Json,
    private val applicationScope: CoroutineScope
) : PriceWebSocketClient {

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    private val _events = MutableSharedFlow<SocketEvent>(extraBufferCapacity = 64)
    private val sessionMutex = Mutex()

    private var session: DefaultClientWebSocketSession? = null
    private var connectionJob: Job? = null
    private var shouldReconnect = false
    private var isShuttingDown = false

    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()
    override val events: Flow<SocketEvent> = _events.asSharedFlow()

    override suspend fun connect() {
        sessionMutex.withLock {
            if (connectionJob?.isActive == true) return

            shouldReconnect = true
            isShuttingDown = false
            connectionJob = applicationScope.launch {
                processorLoop()
            }
        }
    }

    override suspend fun send(message: String) {
        val activeSession = sessionMutex.withLock { session } ?: return

        try {
            activeSession.send(Frame.Text(message))
        } catch (cancellationException: CancellationException) {
            throw cancellationException
        } catch (throwable: Exception) {
            handleTransportFailure(
                activeSession = activeSession,
                throwable = throwable
            )
        }
    }

    override suspend fun disconnect() {
        shouldReconnect = false
        isShuttingDown = false

        val activeJob = sessionMutex.withLock {
            val job = connectionJob
            connectionJob = null
            job
        }

        activeJob?.cancelAndJoin()
        closeCurrentSession()
        _connectionStatus.value = ConnectionStatus.Disconnected
    }

    override suspend fun shutdown() {
        shouldReconnect = false
        isShuttingDown = true

        val activeJob = sessionMutex.withLock {
            val job = connectionJob
            connectionJob = null
            job
        }

        activeJob?.cancelAndJoin()
        closeCurrentSession()
        _connectionStatus.value = ConnectionStatus.Disconnected
    }

    private suspend fun processorLoop() {
        var reconnectAttempts = 0

        try {
            while (shouldReconnect && !isShuttingDown && applicationScope.isActive) {
                _connectionStatus.value = if (reconnectAttempts == 0) {
                    ConnectionStatus.Connecting
                } else {
                    ConnectionStatus.Reconnecting
                }

                val activeSession = try {
                    httpClient.webSocketSession(urlString = SOCKET_URL)
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (throwable: Exception) {
                    val isFatal = reconnectAttempts >= MAX_RECONNECT_ATTEMPTS
                    emitFailure(
                        throwable = throwable,
                        isFatal = isFatal
                    )

                    if (isFatal) {
                        shouldReconnect = false
                        break
                    }

                    reconnectAttempts += 1
                    delay(exponentialBackoffDelay(reconnectAttempts - 1))
                    continue
                }

                sessionMutex.withLock {
                    session = activeSession
                }
                reconnectAttempts = 0
                _connectionStatus.value = ConnectionStatus.Connected

                val disconnectFailure = observeIncomingFrames(activeSession)
                clearSession(activeSession)
                closeSession(activeSession)

                if (!shouldReconnect || isShuttingDown) {
                    break
                }

                if (disconnectFailure != null) {
                    val isFatal = reconnectAttempts >= MAX_RECONNECT_ATTEMPTS
                    emitFailure(
                        throwable = disconnectFailure,
                        isFatal = isFatal
                    )

                    if (isFatal) {
                        shouldReconnect = false
                        break
                    }
                } else {
                    _connectionStatus.value = ConnectionStatus.Reconnecting
                }

                reconnectAttempts += 1
                delay(exponentialBackoffDelay(reconnectAttempts - 1))
            }
        } finally {
            clearSession()
            closeCurrentSession()
            _connectionStatus.value = ConnectionStatus.Disconnected
        }
    }

    private suspend fun observeIncomingFrames(
        activeSession: DefaultClientWebSocketSession
    ): Throwable? {
        return try {
            for (frame in activeSession.incoming) {
                when (frame) {
                    is Frame.Text -> handleTextFrame(frame.readText())
                    is Frame.Close -> return null
                    else -> Unit
                }
            }
            null
        } catch (cancellationException: CancellationException) {
            throw cancellationException
        } catch (throwable: Exception) {
            throwable
        }
    }

    private suspend fun handleTransportFailure(
        activeSession: DefaultClientWebSocketSession,
        throwable: Throwable
    ) {
        clearSession(activeSession)
        closeSession(activeSession)

        if (shouldReconnect && !isShuttingDown) {
            emitFailure(
                throwable = throwable,
                isFatal = false
            )
        } else {
            _connectionStatus.value = ConnectionStatus.Disconnected
        }
    }

    private suspend fun clearSession(
        activeSession: DefaultClientWebSocketSession? = null
    ) {
        sessionMutex.withLock {
            if (activeSession == null || session === activeSession) {
                session = null
            }
        }
    }

    private suspend fun closeCurrentSession() {
        val activeSession = sessionMutex.withLock {
            val currentSession = session
            session = null
            currentSession
        }
        closeSession(activeSession)
    }

    private suspend fun closeSession(
        activeSession: DefaultClientWebSocketSession?
    ) {
        runCatching {
            activeSession?.outgoing?.send(
                Frame.Close(
                    CloseReason(
                        code = CloseReason.Codes.NORMAL,
                        message = "Disconnected by client"
                    )
                )
            )
        }
    }

    private fun SocketPriceMessageDto.toMessage(): LiveQuoteUpdate = LiveQuoteUpdate(
        symbol = symbol,
        price = price,
        timestamp = timestamp,
        description = description
    )

    private suspend fun handleTextFrame(rawPayload: String) {
        val dto = runCatching {
            json.decodeFromString<SocketPriceMessageDto>(rawPayload)
        }.getOrElse { throwable ->
            if (throwable is SerializationException || throwable is IllegalArgumentException) {
                _events.emit(
                    SocketEvent.MalformedPayloadReceived(
                        error = StockFeedError.MalformedPayload(
                            rawPayload = rawPayload,
                            message = "Received malformed stock payload."
                        )
                    )
                )
                return
            }

            throw throwable
        }

        _events.emit(SocketEvent.QuoteReceived(dto.toMessage()))
    }

    private suspend fun emitFailure(
        throwable: Throwable,
        isFatal: Boolean
    ) {
        if (isFatal) {
            _connectionStatus.value = ConnectionStatus.Disconnected
            _events.emit(
                SocketEvent.FatalFailure(
                    error = StockFeedError.Fatal(
                        message = throwable.message ?: "A fatal WebSocket error occurred."
                    )
                )
            )
        } else {
            _connectionStatus.value = ConnectionStatus.Reconnecting
            _events.emit(
                SocketEvent.RecoverableFailure(
                    error = StockFeedError.Recoverable(
                        message = throwable.message ?: "The live feed connection was interrupted."
                    )
                )
            )
        }
    }

    private companion object {
        const val SOCKET_URL = "wss://ws.postman-echo.com/raw"
        const val INITIAL_RECONNECT_DELAY_MS = 1_000L
        const val MAX_RECONNECT_DELAY_MS = 16_000L
        const val MAX_RECONNECT_ATTEMPTS = 5
    }

    private fun exponentialBackoffDelay(attempt: Int): Long {
        val multiplier = 1L shl attempt.coerceAtMost(4)
        return (INITIAL_RECONNECT_DELAY_MS * multiplier).coerceAtMost(MAX_RECONNECT_DELAY_MS)
    }
}
