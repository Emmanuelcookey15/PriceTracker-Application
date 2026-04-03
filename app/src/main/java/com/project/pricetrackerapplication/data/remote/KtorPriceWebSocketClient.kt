package com.project.pricetrackerapplication.data.remote

import com.project.pricetrackerapplication.data.repository.QuoteUpdate
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class KtorPriceWebSocketClient(
    private val httpClient: HttpClient,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PriceWebSocketClient {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    private val _incomingMessages = MutableSharedFlow<QuoteUpdate>(extraBufferCapacity = 64)
    private val sessionMutex = Mutex()

    private var session: DefaultClientWebSocketSession? = null
    private var readJob: Job? = null
    private var reconnectJob: Job? = null
    private var shouldReconnect: Boolean = false
    private var isShuttingDown: Boolean = false

    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()
    override val incomingMessages: Flow<QuoteUpdate> = _incomingMessages.asSharedFlow()

    override suspend fun connect() {
        sessionMutex.withLock {
            if (session != null || reconnectJob?.isActive == true) return

            shouldReconnect = true
            isShuttingDown = false

            val connected = establishConnectionLocked(isRetry = false)
            if (!connected) {
                launchReconnectLocked()
            }
        }
    }

    override suspend fun send(message: QuoteUpdate) {
        sessionMutex.withLock {
            val activeSession = session ?: return
            val payload = json.encodeToString(message.toDto())
            activeSession.send(Frame.Text(payload))
        }
    }

    override suspend fun disconnect() {
        sessionMutex.withLock {
            shouldReconnect = false
            disconnectLocked()
        }
    }

    override suspend fun shutdown() {
        isShuttingDown = true
        disconnect()
        scope.cancel()
    }

    private suspend fun establishConnectionLocked(isRetry: Boolean): Boolean {
        _connectionStatus.value = if (isRetry) {
            ConnectionStatus.RECONNECTING
        } else {
            ConnectionStatus.CONNECTING
        }

        return runCatching {
            httpClient.webSocketSession(urlString = SOCKET_URL)
        }.fold(
            onSuccess = { webSocketSession ->
                reconnectJob?.cancel()
                reconnectJob = null
                session = webSocketSession
                _connectionStatus.value = ConnectionStatus.CONNECTED
                observeIncomingMessages(webSocketSession)
                true
            },
            onFailure = {
                session = null
                _connectionStatus.value = ConnectionStatus.ERROR
                false
            }
        )
    }

    private fun launchReconnectLocked() {
        if (!shouldReconnect || reconnectJob?.isActive == true || isShuttingDown) return

        reconnectJob = scope.launch {
            var attempt = 0

            while (isActive) {
                if (!shouldReconnect || isShuttingDown) break

                val delayMillis = exponentialBackoffDelay(attempt)
                delay(delayMillis)

                val connected = sessionMutex.withLock {
                    if (!shouldReconnect || session != null || isShuttingDown) {
                        return@withLock session != null
                    }
                    establishConnectionLocked(isRetry = true)
                }

                if (connected) break
                attempt += 1
            }
        }
    }

    private suspend fun disconnectLocked() {
        reconnectJob?.cancel()
        reconnectJob = null
        readJob?.cancel()
        readJob = null

        session?.outgoing?.send(
            Frame.Close(
                CloseReason(
                    code = CloseReason.Codes.NORMAL,
                    message = "Disconnected by client"
                )
            )
        )
        session = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
    }

    private fun observeIncomingMessages(webSocketSession: DefaultClientWebSocketSession) {
        readJob?.cancel()
        readJob = scope.launch {
            try {
                for (frame in webSocketSession.incoming) {
                    if (!isActive) break

                    when (frame) {
                        is Frame.Text -> {
                            val dto = json.decodeFromString<SocketPriceMessageDto>(frame.readText())
                            _incomingMessages.emit(dto.toMessage())
                        }

                        is Frame.Close -> {
                            _connectionStatus.value = ConnectionStatus.DISCONNECTED
                            break
                        }

                        else -> Unit
                    }
                }
            } catch (_: Exception) {
                _connectionStatus.value = ConnectionStatus.ERROR
            } finally {
                sessionMutex.withLock {
                    session = null
                    if (!isShuttingDown && shouldReconnect) {
                        launchReconnectLocked()
                    } else if (_connectionStatus.value != ConnectionStatus.ERROR) {
                        _connectionStatus.value = ConnectionStatus.DISCONNECTED
                    }
                }
            }
        }
    }

    private fun QuoteUpdate.toDto(): SocketPriceMessageDto = SocketPriceMessageDto(
        symbol = symbol,
        price = price,
        timestamp = timestamp
    )

    private fun SocketPriceMessageDto.toMessage(): QuoteUpdate = QuoteUpdate(
        symbol = symbol,
        price = price,
        timestamp = timestamp
    )

    private companion object {
        const val SOCKET_URL = "wss://ws.postman-echo.com/raw"
        const val INITIAL_RECONNECT_DELAY_MS = 1_000L
        const val MAX_RECONNECT_DELAY_MS = 16_000L
    }

    private fun exponentialBackoffDelay(attempt: Int): Long {
        val multiplier = 1L shl attempt.coerceAtMost(4)
        return (INITIAL_RECONNECT_DELAY_MS * multiplier).coerceAtMost(MAX_RECONNECT_DELAY_MS)
    }
}
