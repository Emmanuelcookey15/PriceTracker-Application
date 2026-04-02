package com.project.pricetrackerapplication.data.remote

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
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class KtorPriceWebSocketClient(
    private val httpClient: HttpClient,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PriceWebSocketClient {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val _connectionStatus = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    private val _incomingMessages = MutableSharedFlow<SocketPriceMessage>(extraBufferCapacity = 64)

    private var session: DefaultClientWebSocketSession? = null
    private var readJob: Job? = null

    override val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()
    override val incomingMessages: Flow<SocketPriceMessage> = _incomingMessages.asSharedFlow()

    override suspend fun connect() {
        if (session != null) return

        _connectionStatus.value = ConnectionStatus.CONNECTING

        runCatching {
            httpClient.webSocketSession(urlString = SOCKET_URL)
        }.onSuccess { webSocketSession ->
            session = webSocketSession
            _connectionStatus.value = ConnectionStatus.CONNECTED
            observeIncomingMessages(webSocketSession)
        }.onFailure {
            _connectionStatus.value = ConnectionStatus.ERROR
            disconnect()
        }
    }

    override suspend fun send(message: SocketPriceMessage) {
        val activeSession = session ?: return
        val payload = json.encodeToString(message.toDto())
        activeSession.send(Frame.Text(payload))
    }

    override suspend fun disconnect() {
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
                session = null
                if (_connectionStatus.value != ConnectionStatus.ERROR) {
                    _connectionStatus.value = ConnectionStatus.DISCONNECTED
                }
            }
        }
    }

    fun close() {
        scope.cancel()
    }

    private fun SocketPriceMessage.toDto(): SocketPriceMessageDto = SocketPriceMessageDto(
        symbol = symbol,
        price = price,
        timestamp = timestamp
    )

    private fun SocketPriceMessageDto.toMessage(): SocketPriceMessage = SocketPriceMessage(
        symbol = symbol,
        price = price,
        timestamp = timestamp
    )

    private companion object {
        const val SOCKET_URL = "wss://ws.postman-echo.com/raw"
    }
}
