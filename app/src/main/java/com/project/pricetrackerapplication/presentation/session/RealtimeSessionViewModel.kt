package com.project.pricetrackerapplication.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.usecase.ClearQuotesUseCase
import com.project.pricetrackerapplication.domain.usecase.RealtimeSessionUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RealtimeSessionViewModel(
    private val clearQuotesUseCase: ClearQuotesUseCase,
    private val realtimeSessionUseCase: RealtimeSessionUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(RealtimeSessionState())
    val state = _state.asStateFlow()

    private var connectionJob: Job? = null
    private var publishJob: Job? = null
    private var ingestJob: Job? = null

    init {
        observeRealtimeSession()
        observeFatalFailures()
    }

    fun toggleFeed() {
        if (state.value.isFeedRunning) {
            stopFeed()
        } else {
            startFeed()
        }
    }

    fun startFeed() {
        if (state.value.isFeedRunning) return

        viewModelScope.launch {
            clearQuotesUseCase()
            realtimeSessionUseCase.reset()
            _state.update {
                it.copy(
                    isFeedRunning = true,
                    hasAttemptedConnection = true,
                    lastError = null,
                    hasReceivedData = false
                )
            }

            ensureIngestJob()
            ensureConnectionJob()
            ensurePublishJob()
        }
    }

    fun stopFeed() {
        viewModelScope.launch {
            stopFeedInternal(clearLastError = true)
        }
    }

    private fun observeRealtimeSession() {
        viewModelScope.launch {
            realtimeSessionUseCase.state.collectLatest { sessionData ->
                _state.update {
                    it.copy(
                        connectionStatus = sessionData.connectionStatus,
                        lastError = sessionData.lastError,
                        hasReceivedData = sessionData.hasReceivedData
                    )
                }
            }
        }
    }

    private fun observeFatalFailures() {
        viewModelScope.launch {
            realtimeSessionUseCase.fatalFailures.collectLatest {
                _state.update { currentState ->
                    currentState.copy(isFeedRunning = false)
                }
                publishJob?.cancelAndJoin()
                publishJob = null
                connectionJob?.cancelAndJoin()
                connectionJob = null
                realtimeSessionUseCase.disconnect()
            }
        }
    }

    private fun ensureIngestJob() {
        if (ingestJob?.isActive == true) return

        ingestJob = viewModelScope.launch {
            realtimeSessionUseCase.collectEvents()
        }
    }

    private fun ensureConnectionJob() {
        if (connectionJob?.isActive == true) return

        connectionJob = viewModelScope.launch {
            realtimeSessionUseCase.runConnectionLoop()
        }
    }

    private fun ensurePublishJob() {
        if (publishJob?.isActive == true) return

        publishJob = viewModelScope.launch {
            realtimeSessionUseCase.publishUpdates()
        }
    }

    private suspend fun stopFeedInternal(clearLastError: Boolean) {
        if (!state.value.isFeedRunning && connectionJob == null && publishJob == null && ingestJob == null) return

        _state.update { currentState ->
            currentState.copy(
                isFeedRunning = false,
                lastError = if (clearLastError) null else currentState.lastError
            )
        }

        publishJob?.cancelAndJoin()
        publishJob = null
        connectionJob?.cancelAndJoin()
        connectionJob = null
        ingestJob?.cancelAndJoin()
        ingestJob = null
        realtimeSessionUseCase.disconnect()

        if (clearLastError) {
            realtimeSessionUseCase.clearError()
        }
    }
}
