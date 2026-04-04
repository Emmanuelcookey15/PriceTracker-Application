package com.project.pricetrackerapplication.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.usecase.ObserveFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.StartFeedUseCase
import com.project.pricetrackerapplication.domain.usecase.StopFeedUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedViewModel(
    private val observeFeedUseCase: ObserveFeedUseCase,
    private val startFeedUseCase: StartFeedUseCase,
    private val stopFeedUseCase: StopFeedUseCase,
    private val uiStateMapper: FeedUiStateMapper
) : ViewModel() {
    private val flashController = FeedFlashController(viewModelScope)

    val uiState: StateFlow<FeedUiState> = combine(
        observeFeedUseCase().onEach { feedData ->
            if (!feedData.isFeedRunning) {
                flashController.clearAll()
            } else {
                flashController.onQuotesUpdated(feedData.quotes)
            }
        },
        flashController.flashDirections
    ) { feedData, flashDirections ->
            uiStateMapper.map(
                connectionStatus = feedData.connectionStatus,
                isFeedRunning = feedData.isFeedRunning,
                lastError = feedData.lastError,
                hasReceivedData = feedData.hasReceivedData,
                hasAttemptedConnection = feedData.hasAttemptedConnection,
                quotes = feedData.quotes,
                flashDirections = flashDirections
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FeedUiState.Disconnected(
                connectionStatus = com.project.pricetrackerapplication.domain.model.ConnectionStatus.Idle,
                isFeedRunning = false,
                message = "The live feed is stopped."
            )
        )

    fun toggleFeed() {
        viewModelScope.launch {
            if (uiState.value.isFeedRunning) {
                stopFeedUseCase()
            } else {
                startFeedUseCase()
            }
        }
    }
}
