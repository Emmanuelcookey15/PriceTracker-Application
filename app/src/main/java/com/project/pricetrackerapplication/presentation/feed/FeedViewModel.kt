package com.project.pricetrackerapplication.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedViewModel(
    private val repository: StockRepository
) : ViewModel() {

    val uiState: StateFlow<FeedUiState> = combine(
        repository.connectionStatus,
        repository.isFeedRunning,
        repository.quotes
    ) { connectionStatus, isFeedRunning, quotes ->
        FeedUiState(
            quotes = quotes,
            connectionStatus = connectionStatus,
            isFeedRunning = isFeedRunning
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState()
    )

    fun toggleFeed() {
        viewModelScope.launch {
            if (repository.isFeedRunning.value) {
                repository.stopFeed()
            } else {
                repository.startFeed()
            }
        }
    }
}
