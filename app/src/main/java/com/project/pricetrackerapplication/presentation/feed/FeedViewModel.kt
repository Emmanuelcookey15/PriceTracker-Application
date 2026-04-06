package com.project.pricetrackerapplication.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.usecase.ObserveQuotesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

class FeedViewModel(
    private val observeQuotesUseCase: ObserveQuotesUseCase,
    private val contentStateMapper: FeedContentStateMapper
) : ViewModel() {
    private val flashController = FeedFlashController(viewModelScope)

    val contentState: StateFlow<FeedContentState> = combine(
        observeQuotesUseCase().onEach { quotes ->
            if (quotes.isEmpty()) {
                flashController.clearAll()
            } else {
                flashController.onQuotesUpdated(quotes)
            }
        },
        flashController.flashDirections
    ) { quotes, flashDirections ->
            contentStateMapper.map(
                quotes = quotes,
                flashDirections = flashDirections
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FeedContentState()
        )
}
