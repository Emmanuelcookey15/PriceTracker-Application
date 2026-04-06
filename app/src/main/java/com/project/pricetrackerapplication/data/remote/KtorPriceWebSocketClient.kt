package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.data.realtime.config.RealtimeFeedConfig
import com.project.pricetrackerapplication.data.realtime.model.RealtimeQuoteUpdate
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.StockFeedError
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class KtorPriceWebSocketClient(
    private val httpClient: HttpClient,
    private val json: Json,
    private val realtimeFeedConfig: RealtimeFeedConfig
) : PriceWebSocketClient {

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Idle)
    private val _events = MutableSharedFlow<SocketEvent>(extraBufferCapacity = 64)
    private val sessionMutex = Mutex()

    private var session: DefaultClientWebSocketSession? = null
    @Volatile
    private var shouldReconnect = false
    @Volatile
    private var isProcessing = false

    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()
    override val events: Flow<SocketEvent> = _events.asSharedFlow()

    override suspend fun runConnectionLoop() {
        val shouldStart = sessionMutex.withLock {
            if (isProcessing) {
                false
            } else {
                shouldReconnect = true
                isProcessing = true
                true
            }
        }

        if (!shouldStart) return

        try {
            processorLoop()
        } finally {
            sessionMutex.withLock {
                isProcessing = false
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
        closeCurrentSession()
        _connectionStatus.value = ConnectionStatus.Disconnected
    }

    private suspend fun processorLoop() {
        var reconnectAttempts = 0

        try {
            while (shouldReconnect && currentCoroutineContext().isActive) {
                _connectionStatus.value = if (reconnectAttempts == 0) {
                    ConnectionStatus.Connecting
                } else {
                    ConnectionStatus.Reconnecting
                }

                val activeSession = try {
                    httpClient.webSocketSession(urlString = realtimeFeedConfig.socketUrl)
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (throwable: Exception) {
                    val isFatal = reconnectAttempts >= realtimeFeedConfig.maxReconnectAttempts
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

                if (!shouldReconnect) {
                    break
                }

                if (disconnectFailure != null) {
                    val isFatal = reconnectAttempts >= realtimeFeedConfig.maxReconnectAttempts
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

        if (shouldReconnect) {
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

    private fun SocketPriceMessageDto.toMessage(): RealtimeQuoteUpdate = RealtimeQuoteUpdate(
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

    private fun exponentialBackoffDelay(attempt: Int): Long {
        val multiplier = 1L shl attempt.coerceAtMost(4)
        return (realtimeFeedConfig.initialReconnectDelayMs * multiplier)
            .coerceAtMost(realtimeFeedConfig.maxReconnectDelayMs)
    }
}
